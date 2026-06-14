---
title: Phase 5 规格 - 工具调用与 MCP
---

# 工具调用与 MCP

## 功能

- @Tool 注解为 Agent 添加工具（文档搜索、计算器）
- 构建 MCP Server 暴露文档搜索能力
- 流式返回 Agent 回答

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/agent/chat/stream | POST | 流式 Agent 回答 (SSE) |
| /mcp | POST | MCP JSON-RPC over SSE |

## 工具

- searchKnowledgeBase：搜索已上传文档
- calculator：简单计算

## 验收

1. Agent 能自主决定调用工具
2. /api/agent/chat/stream 返回 SSE 流
