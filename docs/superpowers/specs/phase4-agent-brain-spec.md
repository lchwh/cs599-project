---
title: Phase 4 规格 - Agent 大脑
---

# Agent 大脑

## 功能

用 LangChain4j AiServices 声明 Agent，具备对话记忆和系统指令。

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/agent/chat | POST | Agent 问答，body: { "message": "..." }

## 组件

- RagAgent：AiServices 接口
- AgentConfig：创建 AiService Bean + 配置记忆
- AgentController：REST 端点

## 验收

1. Agent 记住对话历史（同一会话中能引用上文）
2. 回答遵循系统指令
