---
title: RAG 系统设计规格
version: v1.0
date: 2026-06-14
---

# Enterprise Agentic RAG 系统设计

## 技术栈

| 组件 | 技术 |
|------|------|
| 语言 | Java 17+ |
| 框架 | Spring Boot 3.3 |
| AI 编排 | LangChain4j 1.0.0-beta |
| LLM | 通义千问 Qwen-Plus (DashScope) |
| 嵌入模型 | DashScope text-embedding-v4 |
| 向量存储 | Phase 2-3: In-Memory / Phase 5+: ChromaDB |
| 文档解析 | Apache Tika |
| 前端 | Vue 3 + Vite |
| 测试 | JUnit 5 |

## 架构

```
Vue 3 → REST API → Spring Boot → LangChain4j → DashScope (LLM)
                      │
                      ├── document/  (文档处理、切分、向量化)
                      ├── retrieval/ (语义检索)
                      ├── agent/     (ReAct、工具调用)
                      └── mcp/       (MCP Server)
```

## 目录结构

```
Enterprise-agentic-rag/
├── docs/superpowers/specs/         # 规格文档
├── src/main/java/com/rag/
│   ├── Application.java
│   ├── config/
│   ├── document/                   # Phase 2
│   │   ├── DocumentController.java
│   │   ├── DocumentParser.java
│   │   ├── TextSplitter.java
│   │   └── EmbeddingService.java
│   ├── retrieval/                  # Phase 3
│   │   ├── RetrievalService.java
│   │   └── VectorStoreConfig.java
│   ├── agent/                      # Phase 4-5
│   │   ├── RagAgent.java
│   │   ├── AgentTools.java
│   │   └── MemoryConfig.java
│   └── mcp/                        # Phase 5
│       └── RagMcpServer.java
├── src/main/resources/application.yml
├── src/test/java/com/rag/
├── frontend/                       # Phase 6
│   └── src/
├── pom.xml
└── CLAUDE.md
```

## API 端点

| 端点 | 方法 | 描述 | Phase |
|------|------|------|-------|
| /api/documents/upload | POST | 上传文档 | 2 |
| /api/documents | GET | 文档列表 | 2 |
| /api/query | POST | 基础 RAG 问答 | 3 |
| /api/agent/chat | POST | Agent 问答 (ReAct) | 4 |
| /api/agent/chat/stream | POST | 流式回答 | 5 |
| /mcp | MCP | MCP JSON-RPC | 5 |

## 核心技术要素

| 要素 | 实现 |
|------|------|
| ① SDD | Phase 分规格→测试→实现→验证，每个 Phase 独立 spec 文件 |
| ② 工具/MCP | @Tool 注解 + MCP Server 暴露文档搜索 |
| ③ 记忆 | 三层：ChatMemory (短期) + VectorStore (长期) + MCP (外挂) |
| ④ 状态推理 | LangChain4j AiServices 内置 ReAct 循环 |

## 开发阶段

```
Phase 1 ──→ Phase 2 ──→ Phase 3 ──→ Phase 4 ──→ Phase 5 ──→ Phase 6
项目初始化   文档处理     RAG 检索     Agent      工具+MCP     前端整合
```

| Phase | 目标 | 涉及要素 |
|-------|------|---------|
| 1 项目初始化 | Spring Boot + Maven + 配置 | ① |
| 2 文档处理 | 上传→解析→切分→向量化 | - |
| 3 RAG 检索 | 语义检索 + LLM 回答 | - |
| 4 Agent 大脑 | ReAct 推理循环 | ④ |
| 5 工具+MCP | @Tool + MCP Server + 持久化 | ②③ |
| 6 前端整合 | Vue 3 + 端到端验证 | ①闭环 |

## 配置

```yaml
langchain4j:
  openai:
    api-key: ${DASHSCOPE_API_KEY}
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model: qwen-plus
    temperature: 0.3
  embedding:
    api-key: ${DASHSCOPE_API_KEY}
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model: text-embedding-v4
```
