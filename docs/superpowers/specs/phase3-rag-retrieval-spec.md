---
title: Phase 3 规格 - RAG 检索
---

# RAG 检索

## 功能

接收用户问题，向量检索相关文档片段，拼接上下文，调用 LLM 生成回答。

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/query | POST | RAG 问答，body: { "question": "..." } |

## 流程

question → embedding → search topK → build prompt → LLM → answer

## 验收

1. 上传文档后能检索到相关内容
2. 未上传文档时返回"请先上传文档"
