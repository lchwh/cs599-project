---
title: 05-测试规格
version: v1.0
date: 2026-06-14
---

# 测试规格

## 新增/补全测试（共 38 项）

### 1. 文档处理层

#### 1.1 test_TextSplitter — 边界与异常
1. **shouldRejectNegativeMaxSize** — 构造 `TextSplitter(-1, 10)` 抛 `IllegalArgumentException`
2. **shouldRejectZeroMaxSize** — 构造 `TextSplitter(0, 10)` 抛 `IllegalArgumentException`
3. **shouldRejectNegativeOverlap** — 构造 `TextSplitter(500, -1)` 抛 `IllegalArgumentException`
4. **shouldHandleNullInput** — `split(null)` 返回空列表
5. **shouldNotSplitOnDecimalPoint** — `"价格是3.14元。"` 保持为 1 个片段
6. **shouldNotSplitOnURL** — `"参考 https://example.com/doc 了解更多。"` 不把 URL 中的 `.` 当作句号
7. **shouldHandleOverlapSmallerThanSegmentSize** — overlap > 当前段长度时正确 fallback
8. **shouldHandleVeryLongSingleParagraph** — 10000 字无标点段落不 OOM，所有片段 ≤ maxSize

#### 1.2 test_EmbeddingService — 新增（当前 0 个测试）
9. **shouldEmbedSingleSegment** — mock embeddingModel，验证 `embed()` 调用 store.add
10. **shouldSearchReturnMatchingSegments** — mock embeddingModel + store，验证搜索结果
11. **shouldRejectExcessiveMaxResults** — `search("q", Integer.MAX_VALUE)` 抛异常
12. **shouldHandleNullQuery** — `search(null, 5)` 抛 `IllegalArgumentException`
13. **shouldNotExposeRawStore** — 移除 `getStore()` 或改为防御性拷贝

#### 1.3 test_DocumentController — 补全异常路径
14. **shouldRejectEmptyFile** — 上传空文件返回 400
15. **shouldHandleParserIOException** — mock parser 抛 IOException，返回 500 + error 字段
16. **shouldHandleEmbeddingServiceRuntimeException** — mock embedding 抛 RuntimeException，返回 500
17. **shouldReturnEmptyListWhenNoDocuments** — GET /api/documents 返回 `[]`
18. **shouldRejectNullFileName** — 上传文件名为 null，不崩溃

### 2. 检索层

#### 2.1 test_RetrievalService — 补全异常
19. **shouldRejectNullQuestion** — `query(null)` 抛 `IllegalArgumentException`
20. **shouldRejectBlankQuestion** — `query("   ")` 抛 `IllegalArgumentException`
21. **shouldHandleChatModelApiFailure** — mock chatModel 抛 RuntimeException，正确包装

#### 2.2 test_QueryController — 补全边界
22. **shouldRejectMissingQuestionField** — body `{}` 返回 400
23. **shouldRejectEmptyQuestion** — body `{"question":""}` 返回 400
24. **shouldHandleServiceException** — mock service 抛异常，返回 500

### 3. Agent 层

#### 3.1 test_AgentTools — 补全边界
25. **shouldReturnInfinityErrorForDivisionByZero** — `calculator("1/0")` 返回包含"错误"或"Infinity"的信息
26. **shouldRejectNullExpression** — `calculator(null)` 不崩溃
27. **shouldRejectEmptyQuery** — `searchKnowledgeBase("")` 不崩溃
28. **shouldHandleDeeplyNestedExpression** — `calculator("(((1+2)*3))")` 正确返回 "9"
29. **shouldHandleKnowledgeBaseEmptyQuery** — `searchKnowledgeBase("")` 返回"未找到"信息

#### 3.2 test_AgentController — 补全
30. **shouldRejectEmptyMessage** — body `{"message":""}` 返回 400
31. **shouldRejectMissingMessageField** — body `{}` 返回 400
32. **shouldStreamSentences** — 模拟 `ragAgent.chat("你好")` 返回 "你好。今天天气不错。"，验证 SSE 流返回 2 条 data 事件 + [DONE]
33. **shouldHandleStreamServiceException** — mock service 抛异常，流不崩溃

#### 3.3 test_AgentConfig — 新增
34. **shouldCreateRagAgentBean** — 验证 RagAgent Bean 存在且非 null
35. **shouldConfigureChatMemorySize** — 验证 ChatMemory maxMessages = 10（或可配置值）

### 4. MCP 层

#### 4.1 test_RagMcpServer — 新增（当前 0 个测试）
36. **shouldListTools** — JSON-RPC `{"method":"tools/list"}` 返回工具列表
37. **shouldCallSearchTool** — `{"method":"tools/call","params":{"name":"search_knowledge_base","arguments":{"query":"测试"}}}` 返回搜索结果
38. **shouldRejectUnknownMethod** — `{"method":"invalid"}` 返回错误信息

### 5. 配置层

#### 5.1 test_LangChain4jConfig — 新增
39. **shouldCreateChatModelBean** — 验证 OpenAiChatModel Bean 存在
40. **shouldCreateEmbeddingModelBean** — 验证 OpenAiEmbeddingModel Bean 存在
41. **shouldApplyTemperatureFromConfig** — 验证 temperature 从 application.yml 正确注入

### 6. 集成测试

#### 6.1 test_DocumentUploadE2E — 新增
42. **uploadTxtAndQuery** — 上传 TXT 文件 → 查询关键词 → 回答包含文档内容

## 运行

```bash
mvn test -Dtest="*Test,*Tests" -v
```

预计测试数：17 → 59

## 验收标准

- 所有测试通过
- 无编译警告（deprecation 除外）
- 代码覆盖率 > 80%（line coverage）
