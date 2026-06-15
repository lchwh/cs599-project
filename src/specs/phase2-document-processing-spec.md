---
title: Phase 2 规格 - 文档处理
---

# 文档处理

## 功能

用户上传文档（TXT/PDF/DOCX/Markdown），系统解析纯文本、切分成片段、向量化并存入内存向量库。

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/documents/upload | POST | 上传文档，multipart/form-data，字段名 `file` |
| /api/documents | GET | 列出已处理文档，返回 `[{id, fileName, segmentCount, fileSize}]` |

## 组件

- **DocumentController**：接收上传请求，参数校验，返回结果
- **DocumentParser**：基于 Apache Tika 解析文档为纯文本
- **TextSplitter**：按段落切分，超长段按句子边界切分（maxSize: 500, overlap: 50）
- **EmbeddingService**：调用 DashScope `text-embedding-v4` 向量化，存入 `InMemoryEmbeddingStore`

## 验收

### AC-2.1 正常上传 — TXT 文件

| 项目 | 内容 |
|------|------|
| **前置** | 后端启动，向量库为空 |
| **操作** | `POST /api/documents/upload`，`file=test.txt`（UTF-8 编码，1675 字节） |
| **期望** | HTTP 200，响应体包含 `id`（非空字符串，长度 8）、`fileName`=`"test.txt"`、`segmentCount`（正整数且 ≥1）、`fileSize`=1675 |
| **验证** | `GET /api/documents` 返回数组中包含该文档记录 |

### AC-2.2 正常上传 — PDF 文件

| 项目 | 内容 |
|------|------|
| **前置** | 后端启动 |
| **操作** | 上传一个含中英文混排文本的单页 PDF（≥500 字符） |
| **期望** | HTTP 200，`segmentCount` ≥ 1，`fileName` 为原始文件名 |

### AC-2.3 正常上传 — Markdown 文件

| 项目 | 内容 |
|------|------|
| **前置** | 后端启动 |
| **操作** | 上传 `.md` 文件，内容包含标题、列表、代码块 |
| **期望** | HTTP 200，Tika 正确提取纯文本（去除 Markdown 标记），分段后片段数 ≥ 1 |

### AC-2.4 空文件拒绝

| 项目 | 内容 |
|------|------|
| **前置** | 后端启动 |
| **操作** | 上传一个 0 字节的空 `.txt` 文件 |
| **期望** | HTTP 200，`segmentCount`=0（不崩溃，不返回 500） |

### AC-2.5 超大文件拒绝

| 项目 | 内容 |
|------|------|
| **前置** | `max-file-size` 配置为 10MB |
| **操作** | 上传一个 > 10MB 的文件 |
| **期望** | HTTP 413（Payload Too Large）或 400，响应体包含 `error` 字段，信息包含"文件过大" |

### AC-2.6 TextSplitter — 边界条件

| 项目 | 内容 |
|------|------|
| **操作 1** | `new TextSplitter(-1, 10)` → 抛出 `IllegalArgumentException`，信息含 "maxSize" |
| **操作 2** | `new TextSplitter(0, 10)` → 抛出 `IllegalArgumentException` |
| **操作 3** | `new TextSplitter(500, -1)` → 抛出 `IllegalArgumentException`，信息含 "overlap" |
| **操作 4** | `new TextSplitter(100, 200)` → 抛出 `IllegalArgumentException`，信息含 "overlap must be smaller" |
| **操作 5** | `split(null)` → 返回空列表（`[]`），不抛 NPE |
| **操作 6** | `split("")` → 返回空列表 |
| **操作 7** | `split("   ")` → 返回空列表 |

### AC-2.7 TextSplitter — 分段正确性

| 项目 | 内容 |
|------|------|
| **操作 1** | 输入一段 100 字的中文段落 → 输出 1 个片段，内容完整 |
| **操作 2** | 输入一段 1200 字无段落分隔的中文文本 → 所有输出片段 ≤ 500 字符，相邻片段有重叠 |
| **操作 3** | 输入 `"价格是3.14元。"` → 输出 1 个片段（不在小数点处错误切分） |
| **操作 4** | 输入 `"参考 https://example.com/doc 了解更多。"` → 不在 URL 中的 `.` 处切分 |
| **操作 5** | 输入一段 10000 字无标点的长文本 → 不 OOM，所有片段 ≤ maxSize |

### AC-2.8 DocumentParser — 异常处理

| 项目 | 内容 |
|------|------|
| **操作 1** | 上传文件名为 `null` → HTTP 200（不为空文件时正常处理），不抛 NPE |
| **操作 2** | Mock Tika 抛 `TikaException` → Controller 返回 500，响应体含 `error` 字段 |
| **操作 3** | 上传损坏的 PDF 文件 → HTTP 500，响应体含 `error` 字段，不 crash |

### AC-2.9 EmbeddingService — 功能验证

| 项目 | 内容 |
|------|------|
| **操作 1** | `embed("测试文本")` 调用后，`search("测试", 1)` 返回的结果中包含该文本 |
| **操作 2** | 向量库为空时，`search("任意查询", 5)` 返回空列表 |
| **操作 3** | `search(null, 5)` → 抛出 `IllegalArgumentException` |

### AC-2.10 向量化集成验证

| 项目 | 内容 |
|------|------|
| **前置** | 真实 DashScope API 可用 |
| **操作** | 上传一个包含 "量子计算" 关键词的文档，随后通过 EmbeddingService.search("量子计算", 3) 检索 |
| **期望** | 检索结果非空，排第一的片段包含 "量子计算" |
