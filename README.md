# Enterprise Agentic RAG

## 项目简介

基于 Spring Boot + LangChain4j 的企业级 Agentic RAG（检索增强生成）系统。Agent 可自主调用知识库搜索、摘要生成、算术计算等工具完成复杂问答，通过 MCP Server 将工具能力暴露给外部 AI Client，前端提供文档上传与流式对话界面。

## 方向

**方向一：Agentic AI 原生开发**

以 AI Agent 为核心从头构建，不遗留旧系统约束。Agent 通过 ReAct 模式自主选择工具、检索文档、生成回答，通过 MCP 协议对外暴露工具能力。

## 技术栈

| 组件 | 技术 |
|------|------|
| 语言 | Java 17 |
| 框架 | Spring Boot 3.3 |
| AI 编排 | LangChain4j 1.0.0-beta |
| LLM | 通义千问 Qwen-Plus (DashScope API) |
| 嵌入模型 | DashScope text-embedding-v4 |
| 向量存储 | In-Memory（可迁移至 ChromaDB） |
| 文档解析 | Apache Tika 2.9 |
| 前端 | Vue 3 + Vite + Pinia |
| 测试 | JUnit 5 + Vitest + Playwright |
| 构建 | Maven |

## 架构

```
Vue 3 → REST API → Spring Boot → LangChain4j → DashScope (LLM / Embedding)
                      │
                      ├── document/   (文档解析、切分、向量化存储)
                      ├── retrieval/  (语义检索)
                      ├── agent/      (ReAct Agent、工具调用、对话记忆)
                      ├── mcp/        (MCP Server — JSON-RPC over SSE)
                      └── eval/       (检索+问答质量评估)
```

## 目录结构

```
Enterprise-agentic-rag/
├── docs/superpowers/specs/              # Phase 规格文档
├── src/main/java/com/rag/
│   ├── Application.java                 # Spring Boot 入口
│   ├── config/                          # 配置（CORS、异步、异常处理、RAG 参数）
│   ├── document/                        # 文档处理模块
│   │   ├── DocumentController.java      # 文件上传、列表 API
│   │   ├── DocumentParser.java          # 多格式解析（TXT/PDF/DOCX 等）
│   │   ├── TextSplitter.java            # 文本分段
│   │   ├── EmbeddingService.java        # 向量化与相似搜索
│   │   ├── DocumentStore.java           # 文档/片段存储
│   │   └── DocumentRecord.java          # 文档记录实体
│   ├── retrieval/                       # 检索模块
│   │   ├── QueryController.java         # 基础问答 API
│   │   └── RetrievalService.java        # 检索+LLM 回答
│   ├── agent/                           # Agent 模块
│   │   ├── RagAgent.java                # Agent 接口（AiServices 动态代理）
│   │   ├── AgentController.java         # 对话 API（含流式 SSE）
│   │   ├── AgentConfig.java             # Agent 记忆、工具注册
│   │   ├── AgentTools.java              # 5 个 @Tool 工具实现
│   │   └── FeedbackRecord.java          # 反馈实体
│   ├── mcp/                             # MCP Server
│   │   └── RagMcpServer.java            # MCP JSON-RPC（tools/list、tools/call）
│   └── eval/                            # 评估模块
│       ├── EvaluationController.java     # 评估 API
│       └── EvaluationService.java        # 评估计算逻辑
├── src/main/resources/application.yml   # 应用配置
├── src/test/java/com/rag/               # 后端测试
├── frontend/                            # Vue 3 前端
│   └── src/
│       ├── components/                  # ChatPanel / DocumentUpload / SettingsModal / ToastContainer
│       ├── composables/                 # 组合式函数
│       ├── stores/                      # Pinia 状态管理
│       ├── api/                         # HTTP Client 封装
│       └── styles/                      # 样式
├── pom.xml                              # Maven 构建
└── run_eval.py                          # 自动化评估脚本
```

## 核心能力

| 能力 | 说明 |
|------|------|
| 文档上传与解析 | 支持 TXT/PDF/DOCX/MD/HTML 等多格式，自动分段向量化 |
| 语义检索 | 基于向量相似度搜索，返回最相关文档片段 |
| ReAct Agent | Agent 自主决策调用工具（搜索→阅读→总结→回答） |
| 工具调用 | searchKnowledgeBase / calculator / generateSummary / knowledgeStats / submitFeedback |
| MCP Server | 符合 MCP 协议，可将工具暴露给 Claude Desktop 等外部 Client |
| 流式对话 | SSE token-by-token 实时输出 |
| 对话记忆 | 多轮对话上下文维护 |
| 评估框架 | 内置 RAG 检索+问答质量评估 |

## 核心技术要素

| 要素 | 实现方式 |
|------|----------|
| ① SDD 规格驱动开发 | 每个 Phase 独立 spec 文件（`docs/superpowers/specs/`），按 spec→test→implement→verify 流程推进 |
| ② 工具使用 / MCP 协议 | 5 个 `@Tool` 注解工具 + `RagMcpServer` 实现 JSON-RPC 2.0 的 `tools/list` 和 `tools/call`，可通过 SSE 接入外部 Client |
| ③ 记忆机制 | **对话窗口记忆**：`ChatMemory` 维护多轮上下文（`rag.memory.max-messages: 10`）；**向量存储**：In-Memory 存储文档向量，支持语义相似搜索 |
| ④ 可观测性与评估 | **评估框架**：`eval/` 包内置检索+问答质量评估（`EvaluationService`），配套 `run_eval.py` 自动化脚本；**工具调用追踪**：`ToolCallListener` 记录每次工具调用起止与结果；**日志**：分级配置 `com.rag: DEBUG` |
| ⑤ 多步骤推理 | ReAct 循环（think→act→observe→answer），由 LangChain4j AiServices 动态代理实现，Agent 自主决策调用工具 |

> ⑤ 当前为单 Agent ReAct 模式，未引入 LangGraph 多 Agent 编排（设计预留 Phase 7）。

## 环境搭建

### 1. 依赖安装

```bash
# 后端
./mvnw install

# 前端
cd frontend && npm install
```

### 2. 环境变量配置

⚠️ **禁止将 API Key 硬编码或提交至仓库。**

```bash
export DASHSCOPE_API_KEY=your-dashscope-api-key
```

LLM 服务和嵌入模型共用此 Key，指向阿里云 DashScope（灵积）平台。

### 3. 启动步骤

```bash
# 启动后端（默认 :8080）
./mvnw spring-boot:run

# 启动前端开发服务器（:5173）
cd frontend && npm run dev
```

打开 `http://localhost:5173` 使用完整界面，或直接调用 API：

```bash
# 上传文档
curl -X POST http://localhost:8080/api/documents/upload -F "file=@sample.txt"

# Agent 对话
curl -X POST http://localhost:8080/api/agent/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"这份文档讲了什么？"}'

# Agent 流式对话
curl -X POST http://localhost:8080/api/agent/chat/stream \
  -H "Content-Type: application/json" \
  -d '{"message":"总结文档要点"}'
```

## API 端点

| 端点 | 方法 | 说明 |
|------|------|------|
| `/api/documents/upload` | POST | 上传文档 |
| `/api/documents` | GET | 文档列表 |
| `/api/query` | POST | 基础 RAG 问答 |
| `/api/agent/chat` | POST | Agent 对话 (ReAct + 工具调用) |
| `/api/agent/chat/stream` | POST | Agent 流式对话 (SSE) |
| `/mcp` | POST | MCP JSON-RPC 端点 |

## 测试

```bash
# 后端单元测试
./mvnw test

# 前端单元测试
cd frontend && npm test

# 前端 E2E 测试
cd frontend && npm run test:e2e

# 自动化评估
python run_eval.py
```

## 项目状态

- [x] Phase 1：系统设计与技术选型
- [x] Phase 2：文档处理（上传、解析、分段、向量化）
- [x] Phase 3：RAG 检索（语义搜索 + LLM 回答）
- [x] Phase 4：Agent 大脑（ReAct + 对话记忆）
- [x] Phase 5：工具与 MCP（5 个 @Tool + MCP Server）
- [x] Phase 6：前后端集成（Vue 3 前端 + 流式对话 + 评估框架）
- [ ] Final
