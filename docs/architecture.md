# Enterprise Agentic RAG — 架构设计文档

## 1. 系统概述

Enterprise Agentic RAG 是一个基于 Spring Boot + LangChain4j 的企业级检索增强生成系统。系统采用 **ReAct Agent 模式**，AI Agent 可自主调用知识库搜索、文档内容获取等工具完成复杂问答，通过 **MCP JSON-RPC 2.0 Server** 将工具能力暴露给外部 AI Client（如 Claude Desktop），前端提供文档上传与 SSE 流式对话界面。

## 2. 核心分层架构

![核心分层架构图](../diagrams/核心分层架构图.png)

系统采用 **5 层分层架构**：

| 层级 | 组件 | 职责 |
|------|------|------|
| **前端层** | Vue 3 + SSE + Markdown 渲染 | 用户交互界面，支持文档上传与流式对话 |
| **API 层** | Spring Boot 3.3.5 / WebSocket + REST Controller | HTTP/WebSocket 端点路由，请求校验与分发 |
| **Agent 层** | AiServices + 5 @Tool + ReAct | 核心 Agent 大脑：动态代理、工具编排、对话记忆 |
| **文档处理层** | Apache Tika + 分片上传 + Kafka | 多格式文件解析、文本分割、异步流水线处理 |
| **基础设施层** | DashScope (Qwen-Plus + text-embedding-v4) / InMemoryEmbeddingStore / MCP Client | LLM 推理、向量编码、向量存储、MCP 客户端通信 |
| **协议暴露层** | MCP JSON-RPC 2.0 Server / SSE Dual-Stream | 对外暴露工具能力，SSE 双流输出（TokenStream + ToolCallStream） |

## 3. Agent ReAct 交互流程

![Agent ReAct 交互流程图](../diagrams/Agent_ReAct交互流程图.png)

Agent 采用 **ReAct (Reasoning + Acting)** 循环模式工作：

1. **用户输入** → 通过 WebSocket 发送查询
2. **AiServices 动态代理** → `RagAgent.chat(query)` 启动 Agent 会话
3. **LLM Thought** → LLM 推理下一步行动（需要搜索？需要阅读？可以回答？）
4. **Act - 工具调用** → 从 5 个工具中选择并执行：
   - `searchByVector` — 向量语义检索
   - `searchByKeyword` — 关键词全文检索
   - `searchByHybrid` — 混合检索（向量+关键词融合）
   - `getFileContent` — 获取完整文件内容
   - `queryAllFileInfo` — 查询所有已上传文件信息
5. **ToolCallEvent** → `ToolCallListener` 发布工具调用事件到 SSE 流
6. **Observation 注入** → 工具执行结果作为 Observation 回注给 LLM
7. **循环/回答**：
   - 信息不足 → 回到 Step 3 继续 ReAct 循环
   - 信息充分 → 通过 **TokenStream** 流式输出最终回答

### 双流机制

系统实现了 **SSE Dual-Stream** 架构：
- **TokenStream**: 输出 LLM 生成的回答 token 流（用户看到的文字）
- **ToolCallStream**: 输出工具调用事件流（调试/监控用）

两条流独立推送，前端可选择性消费。

## 4. 数据流设计

![数据流设计图](../diagrams/数据流设计图.png)

### 数据流 A：文档上传处理流

```
用户上传文件 → 分片上传(Chunk) → Tika 文档解析 → 文本分割(Segment)
    → Embedding 编码(DashScope text-embedding-v4) → 存入 EmbeddingStore → 上传完成响应
```

关键特性：
- **分片上传**：大文件分块传输，避免超时
- **多格式解析**：Apache Tika 支持 TXT/PDF/DOCX/MD/HTML 等 20+ 格式
- **智能分段**：按语义边界切分（段落重叠保证上下文连贯）
- **向量化存储**：每个片段生成 embedding 向量存入 InMemoryEmbeddingStore

### 数据流 B：Agent 流式问答流

```
用户发起 SSE 连接 → ReAct Agent 推理 → 工具检索(Vector/Keyword/Hybrid)
    → SSE 双流输出(TokenStream + ToolCallStream) → [DONE] → 用户
```

错误处理路径：Agent 推理异常时进入错误处理分支，返回友好错误信息而非崩溃。

## 5. 核心技术选型理由

| 技术决策 | 选型 | 理由 |
|----------|------|------|
| AI 编排框架 | LangChain4j | 原生 Java 生态，AiServices 动态代理零样板代码 |
| Agent 模式 | ReAct | 适合知识库问答场景（搜索→阅读→总结→回答） |
| LLM | Qwen-Plus | 中文能力强，DashScope API 低延迟 |
| Embedding | text-embedding-v4 | DashScope 最新模型，中文语义理解优秀 |
| 向量存储 | InMemoryEmbeddingStore | 单机部署简单，预留 ChromaDB 迁移接口 |
| 文档解析 | Apache Tika | 工业级多格式解析，Spring Boot 集成方便 |
| 协议 | MCP JSON-RPC 2.0 | 业界标准 AI Agent 协议，可接入 Claude Desktop 等 |
| 前端 | Vue 3 + Vite | 轻量快速，Composition API 适合复杂状态管理 |

## 6. 扩展性设计

当前架构为后续扩展预留了清晰的扩展点：

1. **向量存储迁移**：InMemoryEmbeddingStore → ChromaDB / Milvus / PGVector
2. **多 Agent 编排**：引入 LangGraph 实现 Multi-Agent 协作
3. **Rerank 模型**：在检索后加入重排序提升精度
4. **知识图谱**：结合 GraphRAG 实现实体关系推理
5. **评估增强**：接入 RAGAS / TruLens 自动化评测框架
6. **部署形态**：Kubernetes Operator 化，支持水平扩缩容

## 7. 相关图表

| 图表 | 文件路径 | 说明 |
|------|----------|------|
| 核心分层架构图 | `diagrams/核心分层架构图.{png,svg}` | 5 层系统架构总览 |
| Agent ReAct 交互流程图 | `diagrams/Agent_ReAct交互流程图.{png,svg}` | Agent 思考-行动循环流程 |
| 数据流设计图 | `diagrams/数据流设计图.{png,svg}` | 文档上传 + 问答双数据流 |
