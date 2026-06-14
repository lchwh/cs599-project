---
title: Phase 2 规格 - 文档处理
---

# 文档处理

## 功能

用户上传文档（PDF/Word/TXT），系统解析文本、切分成段落、向量化并存入向量库。

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/documents/upload | POST | 上传文档，multipart/form-data |
| /api/documents | GET | 列出已处理文档 |

## 组件

- DocumentController：接收 HTTP 请求
- DocumentParser：Apache Tika 解析文档为纯文本
- TextSplitter：按段落/固定长度切分文本
- EmbeddingService：调用 DashScope 向量化

## 验收

1. 上传 PDF 返回 200 + 文档 ID
2. GET /api/documents 返回文档列表
3. 文本正确解析和切分
