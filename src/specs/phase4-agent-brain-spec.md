---
title: Phase 4 规格 - Agent 大脑
---

# Agent 大脑

## 功能

用 LangChain4j AiServices 声明式构建 Agent，具备对话记忆（ChatMemory）、系统指令（SystemMessage）和工具调用能力。

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/agent/chat | POST | Agent 问答，body: `{ "message": "..." }`，返回 `{ "answer": "..." }` |

## 组件

- **RagAgent**：AiServices 接口，`String chat(String userMessage)`
- **AgentConfig**：创建 AiServices Bean，注入 ChatModel、ChatMemory、AgentTools
- **AgentController**：REST 端点，含参数校验
- **ChatMemory**：`MessageWindowChatMemory.withMaxMessages(10)`

## 验收

### AC-4.1 单轮对话

| 项目 | 内容 |
|------|------|
| **前置** | 后端启动，LLM API 可用 |
| **操作** | `POST /api/agent/chat`，`{"message": "你好，请用一句话介绍自己"}` |
| **期望** | HTTP 200，`answer` 非空字符串（≥ 5 个字符），回复内容通顺，不与问题矛盾 |

### AC-4.2 对话记忆 — 多轮引用上文

| 项目 | 内容 |
|------|------|
| **前置** | 新会话（memory 为空） |
| **操作 1** | `POST /api/agent/chat`，`{"message": "我叫小明，是一名 Java 程序员"}` |
| **期望** | HTTP 200 |
| **操作 2** | `POST /api/agent/chat`，`{"message": "我叫什么名字？我的职业是什么？"}` |
| **期望** | 回答中包含 "小明" 和 "Java"（或"程序员"），证明 Agent 记住了上文 |
| **操作 3** | `POST /api/agent/chat`，`{"message": "请重复一遍我刚才问你的第一个问题"}` |
| **期望** | 回答中能够复述出"请用一句话介绍自己"或类似语义 |

### AC-4.3 记忆窗口限制

| 项目 | 内容 |
|------|------|
| **前置** | `maxMessages=10`（保留 5 轮对话） |
| **操作** | 连续发送 8 轮不相关消息（例如 "说1" → "说2" → ... → "说8"），第 9 轮问 "我说过的第一句话是什么？" |
| **期望** | Agent 无法准确回忆第 1 轮的内容（因为已被窗口淘汰），但能回忆最近几轮的内容 |

### AC-4.4 参数校验

| 项目 | 内容 |
|------|------|
| **操作 1** | Body 为空 `{}` → HTTP 400，信息说明 message 缺失 |
| **操作 2** | `{"message": ""}` → HTTP 400，信息说明 message 不能为空 |
| **操作 3** | `{"message": "   "}` → HTTP 400，纯空白字符拒绝 |
| **操作 4** | 请求体不是合法 JSON → HTTP 400/500，不 crash |

### AC-4.5 LLM 异常容错

| 项目 | 内容 |
|------|------|
| **操作** | Mock ChatModel 调用抛 RuntimeException |
| **期望** | Controller 返回 500，响应体含 `error` 信息，服务不崩溃，后续请求正常 |

### AC-4.6 Bean 存在性验证

| 项目 | 内容 |
|------|------|
| **操作 1** | 从 Spring Context 获取 `RagAgent` Bean → 非 null |
| **操作 2** | 从 Spring Context 获取 `ChatMemory` Bean → 非 null，`maxMessages` = 10 |
| **操作 3** | 从 Spring Context 获取 `AgentTools` Bean → 非 null |

### AC-4.7 无文档场景的友好提示

| 项目 | 内容 |
|------|------|
| **前置** | 未上传任何文档 |
| **操作** | `POST /api/agent/chat`，`{"message": "文档中提到了什么？"}` |
| **期望** | Agent 诚实回复"没有找到文档"或"请先上传文档"，不编造内容 |
