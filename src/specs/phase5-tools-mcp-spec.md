---
title: Phase 5 规格 - 工具调用与 MCP
---

# 工具调用与 MCP

## 功能

- **@Tool 注解**：为 Agent 添加工具（`searchKnowledgeBase` 文档搜索、`calculator` 计算器）
- **MCP Server**：构建 MCP JSON-RPC 服务暴露文档搜索能力给外部 AI 客户端
- **流式返回**：SSE 格式流式输出 Agent 回答

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/agent/chat | POST | 非流式 Agent 回答，返回 JSON |
| /api/agent/chat/stream | POST | 流式 Agent 回答，SSE 格式 `data: xxx\n\n` |
| /mcp | POST | MCP JSON-RPC over HTTP |

## 工具

- **searchKnowledgeBase(query)**：搜索已上传文档，返回相关片段（最多 3 个）
- **calculator(expression)**：四则运算，支持 `+ - * / ()`，返回计算结果字符串

## 验收

### AC-5.1 Agent 自主调用知识库搜索工具

| 项目 | 内容 |
|------|------|
| **前置** | 已上传包含 "量子计算机使用量子比特进行运算" 的文档 |
| **操作** | `POST /api/agent/chat`，`{"message": "文档中关于量子计算机的描述是什么？"}` |
| **期望** | Agent 的回答中包含 "量子比特" 或文档中的原句，证明它调用了 `searchKnowledgeBase` 工具 |
| **验证手段** | 检查日志中是否有 tool invocation 记录，或回答中引用了文档原文 |

### AC-5.2 Agent 自主调用计算器工具

| 项目 | 内容 |
|------|------|
| **前置** | 后端启动 |
| **操作** | `POST /api/agent/chat`，`{"message": "请帮我计算 (15+25)*8/2 的结果"}` |
| **期望** | 回答中包含 "160"（正确答案），证明 Agent 调用了 `calculator` 工具 |

### AC-5.3 计算器边界与异常

| 项目 | 内容 |
|------|------|
| **操作 1** | `calculator("1/0")` → 返回字符串包含 "错误" 或 "无效"，不抛异常 |
| **操作 2** | `calculator(null)` → 不崩，返回错误提示 |
| **操作 3** | `calculator("")` → 不崩，返回错误提示 |
| **操作 4** | `calculator("(((1+2)*3))")` → 返回 "9" |
| **操作 5** | `calculator("2^3")` → 返回错误提示（不支持 `^` 运算符） |
| **操作 6** | `calculator("abc")` → 返回错误提示 |

### AC-5.4 知识库搜索边界

| 项目 | 内容 |
|------|------|
| **操作 1** | `searchKnowledgeBase("")` → 返回 "未找到相关文档内容"，不崩 |
| **操作 2** | `searchKnowledgeBase(null)` → 不抛 NPE，返回合理提示 |
| **操作 3** | 知识库为空时调用 → 返回 "未找到相关文档内容" |

### AC-5.5 流式返回 — SSE 格式

| 项目 | 内容 |
|------|------|
| **前置** | 后端启动，已上传文档 |
| **操作** | `POST /api/agent/chat/stream`，`{"message": "你好"}`，Accept: text/event-stream |
| **期望** | |
| | 1. Content-Type = `text/event-stream` |
| | 2. 响应体包含 `data:` 开头的行 |
| | 3. 最后一条 data 为 `[DONE]`（流正常终止） |
| | 4. 所有 `data:` 行合并后的内容完整、自然 |
| | 5. 连接正确关闭（无异常断开） |

### AC-5.6 流式返回 — 客户端断开容错

| 项目 | 内容 |
|------|------|
| **前置** | 后端启动 |
| **操作** | 发起 SSE 请求，在收到部分 data 后立即关闭客户端连接 |
| **期望** | 服务端不崩溃，日志中出现 "client may have disconnected" 警告，不影响后续请求 |

### AC-5.7 流式参数校验

| 项目 | 内容 |
|------|------|
| **操作 1** | `{"message": ""}` → SSE 流中包含 `[ERROR]` 事件或 HTTP 400 |
| **操作 2** | `{"message": null}` → SSE 流中包含 `[ERROR]` 事件或 HTTP 400 |

### AC-5.8 MCP Server — 工具列表

| 项目 | 内容 |
|------|------|
| **操作** | `POST /mcp`，body: `{"jsonrpc":"2.0","method":"tools/list","id":1}` |
| **期望** | HTTP 200，`result.tools` 数组中包含 `search_knowledge_base`（或等效名称），工具的 `inputSchema` 描述了 `query` 参数 |

### AC-5.9 MCP Server — 调用搜索工具

| 项目 | 内容 |
|------|------|
| **前置** | 已上传含 "机器学习" 的文档 |
| **操作** | `POST /mcp`，body: `{"jsonrpc":"2.0","method":"tools/call","params":{"name":"search_knowledge_base","arguments":{"query":"机器学习"}},"id":2}` |
| **期望** | HTTP 200，`result.content` 中包含搜索结果，内容含 "机器学习" |

### AC-5.10 MCP Server — 未知方法

| 项目 | 内容 |
|------|------|
| **操作** | `POST /mcp`，body: `{"jsonrpc":"2.0","method":"invalid_method","id":3}` |
| **期望** | 返回 JSON-RPC error 响应，含 `code` 和 `message`，不返回 500 或崩溃 |

### AC-5.11 工具调用 API Key 隔离

| 项目 | 内容 |
|------|------|
| **操作** | 检查 `AgentTools` 和 `RagMcpServer` 的源代码 |
| **期望** | 代码中不含硬编码的 API Key；所有密钥通过配置文件/环境变量注入 |
