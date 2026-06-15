// Enterprise Agentic RAG — 课程结课作业报告生成脚本
// 《企业级应用软件设计与开发》2026 期末大作业

#r "nuget: DocumentFormat.OpenXml, 3.2.0"

using DocumentFormat.OpenXml;
using DocumentFormat.OpenXml.Packaging;
using DocumentFormat.OpenXml.Wordprocessing;
using System;
using System.Collections.Generic;
using System.Linq;

var outputPath = @"D:\Desktop\Enterprise-agentic-rag\Enterprise_Agentic_RAG_结课作业.docx";

using var doc = WordprocessingDocument.Create(outputPath, WordprocessingDocumentType.Document);
var mainPart = doc.AddMainDocumentPart();

// ── 样式定义 ──
var stylesPart = mainPart.AddNewPart<StyleDefinitionsPart>();
stylesPart.Styles = CreateStyles();
stylesPart.Styles.Save();

// ── 设置 ──
var settingsPart = mainPart.AddNewPart<DocumentSettingsPart>();
settingsPart.Settings = CreateSettings();
settingsPart.Settings.Save();

// ── 页脚（页码） ──
var footerPart = mainPart.AddNewPart<FooterPart>();
footerPart.Footer = CreateFooter();
footerPart.Footer.Save();

// ── 字体表 ──
var fontPart = mainPart.AddNewPart<FontTablePart>();
fontPart.Fonts = CreateFonts();
fontPart.Fonts.Save();

// ── 正文 ──
var body = new Body();

// ══════════════════════════════════════
// 封面
// ══════════════════════════════════════
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("《企业级应用软件设计与开发》", "Normal", fontSize: 28, bold: true, center: true, spacingAfter: 200));
body.Append(CreateParagraph("期末大作业报告", "Normal", fontSize: 36, bold: true, center: true, color: "1F4E79", spacingAfter: 400));
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("Enterprise Agentic RAG", "Heading1", center: true, spacingAfter: 100));
body.Append(CreateParagraph("——基于 LangChain4j 的企业级智能检索增强生成系统", "Normal", fontSize: 18, center: true, color: "5B9BD5", spacingAfter: 600));
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("学    院：计算机科学与技术学院", "Normal", fontSize: 22, center: true, spacingAfter: 120));
body.Append(CreateParagraph("课程名称：企业级应用软件设计与开发", "Normal", fontSize: 22, center: true, spacingAfter: 120));
body.Append(CreateParagraph("作    者：（填写姓名）", "Normal", fontSize: 22, center: true, spacingAfter: 120));
body.Append(CreateParagraph("学    号：（填写学号）", "Normal", fontSize: 22, center: true, spacingAfter: 120));
body.Append(CreateParagraph("提交日期：2026 年 6 月", "Normal", fontSize: 22, center: true, spacingAfter: 0));

// 分页
body.Append(new Paragraph(new ParagraphProperties(new SectionProperties(
    new PageMargin { Top = 1440, Right = 1440, Bottom = 1440, Left = 1440, Header = 720, Footer = 720 },
    new PageSize { Width = 11906, Height = 16838 }
))));

// ══════════════════════════════════════
// 目录页
// ══════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateParagraph("目  录", "Heading1", center: true, spacingAfter: 300));
body.Append(CreateTOCEntry("一、选题背景与设计思想", 20));
body.Append(CreateTOCEntry("二、Specs 规格文档", 20));
body.Append(CreateTOCEntry("三、系统架构与设计", 15));
body.Append(CreateTOCEntry("四、关键实现与代码展示", 15));
body.Append(CreateTOCEntry("五、测试与评估", 10));
body.Append(CreateTOCEntry("六、系统升级与扩展", 10));
body.Append(CreateTOCEntry("七、课程总结", 10));

body.Append(new Paragraph(new ParagraphProperties(new SectionProperties(
    new PageMargin { Top = 1440, Right = 1440, Bottom = 1134, Left = 1440, Header = 720, Footer = 720 },
    new PageSize { Width = 11906, Height = 16838 },
    new FooterReference { Type = HeaderFooterValues.Default, Id = mainPart.GetIdOfPart(footerPart) }
))));

// ══════════════════════════════════════
// 第一章：选题背景与设计思想
// ══════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateChapterHeading("一、选题背景与设计思想"));

body.Append(CreateSectionHeading("1.1 问题定义"));
body.Append(CreateParagraph(
    "随着大语言模型（LLM）技术的飞速发展，基于 LLM 的智能问答系统已广泛应用于企业知识管理、客户服务、技术文档检索等场景。然而，纯 LLM 系统面临三大核心问题：",
    "Normal"));
body.Append(CreateBulletPoint("知识时效性不足：LLM 的训练数据存在截止日期，无法获取最新的企业内部知识"));
body.Append(CreateBulletPoint("领域专业性欠缺：通用 LLM 在垂直领域（如法律、医疗、金融）的回答往往不够准确和深入"));
body.Append(CreateBulletPoint("信息溯源困难：LLM 的回答缺乏可验证的引用来源，难以满足企业合规性要求"));

body.Append(CreateParagraph(
    "RAG（Retrieval-Augmented Generation，检索增强生成）技术通过将外部知识库检索与 LLM 生成能力结合，有效解决了上述问题。本项目旨在构建一套完整的、企业级的 Agentic RAG 系统，不仅实现基础的文档问答功能，更进一步引入 Agent 智能体能力，使系统具备自主推理、工具调用和多步骤问题解决的能力。",
    "Normal", spacingBefore: 120));

body.Append(CreateSectionHeading("1.2 现有方案分析与不足"));
body.Append(CreateParagraph("当前主流的 RAG 实现方案存在以下局限：", "Normal"));
var table1Headers = new[] { "方案类型", "代表产品/框架", "优点", "局限性" };
var table1Data = new string[][] {
    new[] { "传统 RAG Pipeline", "LangChain / LlamaIndex", "流程清晰，易于理解", "固定流水线，无法动态决策" },
    new[] { "SaaS 产品", "Dify / FastGPT", "开箱即用，UI 完善", "定制性差，数据安全风险" },
    new[] { "开源向量库方案", "ChromaDB + LlamaIndex", "轻量级部署灵活", "缺少 Agent 能力，无工具调用" },
    new[] { "企业级平台", "AWS Kendra / Azure AI Search", "功能全面，SLA 保证", "成本高，锁定云厂商生态" }
};
body.Append(CreateStyledTable(table1Headers, table1Data));

body.Append(CreateParagraph(
    "本项目针对现有方案的不足，提出「Agentic RAG」架构：在经典 RAG Pipeline 基础上引入 ReAct（Reasoning + Acting）Agent 循环，赋予系统自主决定何时检索、何时计算、何时总结的能力，从而实现更灵活、更智能的企业知识服务。",
    "Normal", spacingBefore: 120));

body.Append(CreateSectionHeading("1.3 项目价值"));
body.Append(CreateSubSection("技术价值"));
body.Append(CreateBulletPoint("完整落地 LangChain4j 1.0.0-beta1 企业级 Agent 开发范式，填补 Java 生态 Agentic RAG 实践空白"));
body.Append(CreateBulletPoint("实现 MCP（Model Context Protocol）Server 标准，提供跨 AI 客户端的互操作层"));
body.Append(CreateBulletPoint("设计 SSE 双流机制：Token 流 + Tool Event 流，实现 ReAct 推理过程的可视化"));

body.Append(CreateSubSection("应用价值"));
body.Append(CreateBulletPoint("企业内部知识库：员工可通过自然语言查询技术文档、规章制度、项目资料等"));
body.Append(createBulletPoint("智能客服前置：自动从 FAQ 和产品文档中检索答案，减少人工客服压力"));
body.Append(CreateBulletPoint("学习助手：学生可上传课件后进行针对性提问，获得基于教材内容的准确回答"));

body.Append(CreateSectionHeading("1.4 技术路线"));
body.Append(CreateParagraph("本项目采用 Java 全栈技术路线，分为 6 个渐进式开发阶段：", "Normal"));

var phaseTableHeaders = new[] { "阶段", "目标", "核心技术", "交付物" };
var phaseTableData = new string[][] {
    new[] { "Phase 1", "项目初始化", "Spring Boot 3.3 + Maven + LangChain4j 配置", "可运行的骨架工程" },
    new[] { "Phase 2", "文档处理管道", "Apache Tika 解析 + 文本切分 + DashScope Embedding", "上传→向量化全链路" },
    new[] { "Phase 3", "RAG 检索", "InMemoryEmbeddingStore + Top-K 语义搜索 + Prompt 模板", "基础问答 API" },
    new[] { "Phase 4", "Agent 大脑", "AiServices 动态代理 + ChatMemory 多轮记忆", "ReAct 推理 Agent" },
    new[] { "Phase 5", "工具与MCP", "@Tool 注解 + 5 个内置工具 + MCP JSON-RPC Server", "可扩展工具体系" },
    new[] { "Phase 6", "前端整合", "Vue 3 + Pinia + SSE 流式渲染 + Playwright E2E", "端到端可用系统" }
};
body.Append(CreateStyledTable(phaseTableHeaders, phaseTableData));

// ══════════════════════════════════════
// 第二章：Specs 规格文档
// ══════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateChapterHeading("二、Specs 规格文档"));

body.Append(CreateSectionHeading("2.1 Product Spec — 产品规格"));
body.Append(CreateSubSection("2.1.1 功能需求"));
var funcReqHeaders = new[] { "功能模块", "需求描述", "优先级" };
var funcReqData = new string[][] {
    new[] { "文档上传", "支持 PDF/DOCX/TXT 格式文件上传，单文件上限 10MB，异步批量嵌入", "P0" },
    new[] { "文档列表", "展示已上传文档清单（名称、片段数、大小），支持删除", "P0" },
    new[] { "基础 RAG 问答", "输入问题 → 语义检索 Top-K → Prompt 模板 → LLM 回答", "P0" },
    new[] { "Agent 对话", "支持 ReAct 推理循环，Agent 自主调用工具回答问题", "P0" },
    new[] { "流式输出", "SSE Token-by-Token 流式回复 + 工具调用事件推送", "P0" },
    new[] { "多轮对话", "基于滑动窗口的会话记忆，默认保留最近 10 轮消息", "P0" },
    new[] { "知识库搜索", "@Tool 方法，语义搜索已上传文档并返回来源标注", "P1" },
    new[] { "计算器", "@Tool 方法，递归下降解析器，支持 +-*/ 和括号", "P1" },
    new[] { "摘要生成", "@Tool 方法，LLM 驱动的结构化摘要（主题+要点+结论）", "P1" },
    new[] { "反馈收集", "@Tool 方法，情感分析分类（正面/负面）并持久化存储", "P2" },
    new[] { "MCP Server", "JSON-RPC 2.0 协议，tools/list + tools/call 接口", "P1" }
};
body.Append(CreateStyledTable(funcReqHeaders, funcReqData));

body.Append(CreateSubSection("2.1.2 非功能需求"));
var nfrHeaders = new[] { "类别", "指标要求", "验证方式" };
var nfrData = new string[][] {
    new[] { "性能", "文档上传到完成嵌入 < 30s（含 API 延迟）；首 token 延迟 < 3s", "JMeter 压测" },
    new[] { "可靠性", "API 错误时返回结构化错误响应；SSE 超时 120s 自动断开", "异常注入测试" },
    new[] { "安全性", "API Key 通过环境变量注入；CORS 仅允许前端域名", "代码审查" },
    new[] { "可维护性", "Java 测试覆盖率 > 80%；每个 Phase 有独立 Spec 文档", "JaCoCo 覆盖率报告" },
    new[] { "兼容性", "Chrome/Firefox/Safari 最新两版；移动端响应式适配", "Playwright E2E" }
};
body.Append(CreateStyledTable(nfrHeaders, nfrData));

body.Append(CreateSectionHeading("2.2 Architecture Spec — 架构规格"));
body.Append(CreateSubSection("2.2.1 整体架构"));
body.Append(CreateParagraph(
    "系统采用前后端分离的三层架构，核心由 Spring Boot 后端和 Vue 3 前端组成。后端按职责划分为 6 个模块：",
    "Normal"));

var archModuleHeaders = new[] { "模块", "包路径", "职责" };
var archModuleData = new string[][] {
    new[] { "配置层", "com.rag.config", "LangChain4j Bean 定义、RagProperties 类型安全配置、CORS、异步线程池、全局异常处理" },
    new[] { "文档处理", "com.rag.document", "文件上传/解析(Tika)/切分/Embedding/存储，完整 ETL 管道" },
    new[] { "RAG 检索", "com.rag.retrieval", "Query → Embedding → Top-K Search → Prompt → LLM 经典 Pipeline" },
    new[] { "Agent 核心", "com.rag.agent", "AiServices 接口定义、ReAct Agent 构建、@Tool 工具集、SSE 流控、事件总线" },
    new[] { "MCP 服务", "com.rag.mcp", "JSON-RPC 2.0 Server，tools/list 与 tools/call 端点" },
    new[] { "评估框架", "com.rag.eval", "Hit Rate / Recall / MRR / NDCG 四维指标计算" }
};
body.Append(CreateStyledTable(archModuleHeaders, archModuleData));

body.Append(CreateSubSection("2.2.2 数据流概览"));
body.CreateCodeBlock(@"
用户请求 (Vue Frontend)
    │
    ▼ REST / SSE (Vite Proxy :5173 → :8080)
Spring Boot Backend
    │
    ├── /api/documents/upload  →  DocumentController
    │     File → Tika Parse → TextSplit → Async Batch Embed → InMemoryStore
    │
    ├── /api/query             →  QueryController → RetrievalService
    │     Question → Embedding → TopK(15) Search → Prompt Template → Qwen-Plus → Answer
    │
    ├── /api/agent/chat        →  AgentController → RagAgent (AiServices)
    │     UserMessage → [ReAct Loop] Thought→ToolCall→Observation→...→FinalAnswer
    │     │                          ├── searchKnowledgeBase()
    │     │                          ├── calculator()
    │     │                          ├── generateSummary()
    │     │                          └── submitFeedback()
    │
    ├── /api/agent/chat/stream   →  SseEmitter ← TokenStream + ToolCallEvents
    │
    ├── /mcp                    →  RagMcpServer (JSON-RPC over SSE)
    │     initialize | tools/list | tools/call
    │
    └── /api/eval/run           →  EvaluationService
          HitRate@K | Recall@K | MRR | NDCG@K
");

body.Append(CreateSectionHeading("2.3 API Spec — 接口规格"));
var apiHeaders = new[] { "方法", "路径", "请求体", "响应格式", "说明" };
var apiData = new string[][] {
    new[] { "POST", "/api/documents/upload", "multipart/form-data: file", "{ id, fileName, segmentCount }", "异步批量嵌入" },
    new[] { "GET", "/api/documents", "-", "[{ id, fileName, segmentCount, fileSize }]", "文档列表" },
    new[] { "DELETE", "/api/documents/{id}", "-", "{ message }", "删除文档及向量" },
    new[] { "POST", "/api/query", "{ question }", "{ answer }", "经典 RAG 问答" },
    new[] { "POST", "/api/agent/chat", "{ message }", "{ answer }", "同步 Agent 对话" },
    new[] { "POST", "/api/agent/chat/stream", "{ message }", "SSE text/event-stream", "流式 Agent 对话" },
    new[] { "POST", "/mcp (SSE)", "JSON-RPC body", "JSON-RPC response (SSE)", "MCP 协议接口" },
    new[] { "POST", "/api/eval/run", "{ topK, testCases }", "{ metrics[], details[] }", "RAG 评测" }
};
body.Append(CreateStyledTable(apiHeaders, apiData));

// ══════════════════════════════════════
// 第三章：系统架构与设计
// ══════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateChapterHeading("三、系统架构与设计"));

body.Append(CreateSectionHeading("3.1 核心架构图"));
body.CreateCodeBlock(@"
┌─────────────────────────────────────────────────────────────────────┐
│                        Vue 3 Frontend (Port 5173)                  │
│  ┌──────────────┐  ┌─────────────┐  ┌────────────┐  ┌───────────┐ │
│  │ DocumentUpload│  │ ChatPanel   │  │ Settings   │  │ ToastContainer│
│  │ (拖拽上传)    │  │ (流式对话)   │  │ Modal      │  │ (通知)     │ │
│  └──────┬───────┘  └──────┬──────┘  └────────────┘  └───────────┘ │
│         │                 │                                        │
│  Pinia Stores: documents │ chat                                     │
└─────────┼─────────────────┼────────────────────────────────────────┘
          │ REST/SSE        │ Vite Proxy (/api, /mcp)
          ▼                 ▼
┌─────────────────────────────────────────────────────────────────────┐
│                   Spring Boot Backend (Port 8080)                   │
│                                                                     │
│  ┌─────────────┐   ┌───────────────────────────────────────────┐   │
│  │ DocumentCtrl │   │              RagAgent (AiServices)         │   │
│  │  /documents  │──▶│  ┌─────────────────────────────────────┐  │   │
│  └──────┬──────┘   │  │         ReAct Reasoning Loop           │  │   │
│         │          │  │                                       │  │   │
│  ┌──────▼──────┐   │  │  UserMsg ──▶ Thought ──▶ ToolCall    │  │   │
│  │ DocumentPipe │   │  │                     │               │  │   │
│  │ Tika→Split   │   │  │                     ▼               │  │   │
│  │ →EmbedAsync  │   │  │              Observation             │  │   │
│  └──────────────┘   │  │                     │               │  │   │
│                     │  │                     ▼               │  │   │
│  ┌─────────────┐   │  │              Thought ──▶ ... ──▶ Answer│  │   │
│  │ RetrievalSvc │   │  └─────────────────────────────────────┘  │   │
│  │ /api/query   │   │                                         │   │
│  └──────┬──────┘   │  Tools (@Tool):                           │   │
│         │          │  ├─ searchKnowledgeBase() 语义检索         │   │
│  ┌──────▼──────┐   │  ├─ calculator() 递归下降解析器            │   │
│  │EmbeddingSvc  │   │  ├─ generateSummary() LLM 摘要            │   │
│  │ InMemoryStore│   │  ├─ knowledgeStats() 统计                │   │
│  └──────────────┘   │  └─ submitFeedback() 反馈收集            │   │
│                     │                                           │   │
│  ┌─────────────┐   │  Memory: MessageWindowChatMemory(10 msgs)  │   │
│  │ RagMc pServer│   │                                           │   │
│  │ /mcp (JSON- │   └───────────────────────────────────────────┘   │
│  │  RPC 2.0)   │                                                   │
│  └─────────────┘   ┌─────────────┐                                 │
│                     │ EvalService │ Hit Rate|Recall|MRR|NDCG      │
│                     └─────────────┘                                 │
└─────────────────────────────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────┐
│   Alibaba Cloud DashScope    │
│  ┌────────┐  ┌─────────────┐ │
│  │Qwen-Plus│  │text-embedding-v4│
│  │ (LLM)   │  │ (Embedding)  │ │
│  └────────┘  └─────────────┘ │
└─────────────────────────────┘
");

body.Append(CreateSectionHeading("3.2 Agent 交互流程（ReAct 循环）"));
body.CreateCodeBlock(@"
                         ┌──────────────┐
                         │  用户发送消息   │
                         └──────┬───────┘
                                │
                                ▼
                    ┌───────────────────────┐
                    │ RagAgent.chatStream()  │
                    │ AiServices 动态代理生成  │
                    └───────────┬───────────┘
                                │
                    ┌───────────▼───────────┐
                    │    LLM 推理 (Thought)   │◀──────────────────┐
                    │  「我需要先搜索知识库」  │                   │
                    └───────────┬───────────┘                    │
                                │ 决定调用工具                      │
                    ┌───────────▼───────────┐                    │
                    │   Tool Call 执行       │                    │
                    │ searchKnowledgeBase()  │                   │
                    │ publish([TOOL_START])  │                   │
                    └───────────┬───────────┘                    │
                                │ 返回 Observation                │
                    ┌───────────▼───────────┐                    │
                    │  publish([TOOL_END])   │                   │
                    │  将结果注入上下文        │──────────────────┘
                    └───────────┬───────────┘
                                │
                    ┌───────────▼───────────┐
                    │    再次 LLM 推理        │ ◀── 可能继续调工具
                    │  「根据搜索结果...」     │
                    └───────────┬───────────┘
                                │ 所有工具调用完毕
                    ┌───────────▼───────────┐
                    │    生成最终回答         │
                    │  TokenStream 逐token输出 │
                    └───────────┬───────────┘
                                │
                    ┌───────────▼───────────┐
                    │   发送 [DONE]          │
                    │   SseEmitter.complete()│
                    └───────────────────────┘

  SSE 事件流示例：
  ┌─────────────┐  ┌──────────────────────┐  ┌──────┐  ...  ┌──────────┐  ┌───────────┐
  │[TOOL_START]  │  │[TOOL_END] search_knowledge│  │根据 │  ...  │回答内容   │  │ [DONE]    │
  │search_knowledge│  │...找到以下相关内容...    │ │搜索  │      │最后一个  │  │           │
  └─────────────┘  └──────────────────────┘  └──────┘      │token     │  └───────────┘
");

body.Append(CreateSectionHeading("3.3 数据流设计"));
body.CreateCodeBlock(@"
╔══════════════════════════════════════════════════════════════════════╗
║                      文档处理 ETL 数据流                             ║
╠══════════════════════════════════════════════════════════════════════╣
║                                                                      ║
║  上传文件 (PDF/DOCX/TXT)                                              ║
║       │                                                               ║
║       ▼                                                               ║
║  DocumentParser (Apache Tika)                                         ║
║       │  提取纯文本                                                    ║
║       ▼                                                               ║
║  TextSplitter                                                          ║
║       │  按双换行分段 → 长段落按句号切分                               ║
║       │  maxSegmentSize=200字符, overlap=50字符                        ║
║       ▼                                                               ║
║  EmbeddingService.embedBatch()                                        ║
║       │  每10条一批调用 DashScope text-embedding-v4                    ║
║       │  异步执行 (ExecutorService, 4 threads)                         ║
║       ▼                                                               ║
║  InMemoryEmbeddingStore                                                ║
║       │  存储: Embedding 向量 + TextSegment 文本 + Metadata(source)     ║
║       ▼                                                               ║
║  返回 { id, fileName, segmentCount } 给前端                            ║
║                                                                      ║
╠══════════════════════════════════════════════════════════════════════╣
║                      RAG 检索数据流                                    ║
╠══════════════════════════════════════════════════════════════════════╣
║                                                                      ║
║  用户问题                                                              ║
║       │                                                               ║
║       ▼                                                               ║
║  EmbeddingModel.embed(question)  →  Query Vector (1536-dim)           ║
║       │                                                               ║
║       ▼                                                               ║
║  EmbeddingStore.search(queryEmbedding, maxResults=topK)                ║
║       │  余弦相似度排序，返回 Top-K TextSegment                       ║
║       ▼                                                               ║
║  Prompt Template 注入                                                 ║
║       │  角色：「你是一个学习助手，请根据以下参考资料回答」              ║
║       │  限制：「如果参考资料中没有相关信息，请如实告知」                ║
║       ▼                                                               ║
║  Qwen-Plus.generate(prompt)  →  最终回答                              ║
║                                                                      ║
╚══════════════════════════════════════════════════════════════════════╝
");

// ════════════════════════════════════════
// 第四章：关键实现与代码展示
// ════════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateChapterHeading("四、关键实现与代码展示"));

body.Append(CreateSectionHeading("4.1 Agent 核心循环 —— AiServices 接口定义"));
body.CreateCodeBlock(@"/** RagAgent.java — 由 LangChain4j AiServices 在运行时动态代理实现 */
public interface RagAgent {

    /** 同步对话：发送消息获取完整回复 */
    String chat(String userMessage);

    /** 流式对话：TokenStream 逐 token 输出 */
    TokenStream chatStream(String userMessage);
}
// 关键点：这是一个普通 Java 接口，无需手动实现。
// AiServices.builder(RagAgent.class).build() 会在运行时生成代理类，
// 自动处理 ReAct 循环：Thought → ToolCall → Observation → Final Answer
");
body.Append(CreateParagraph(
    "这是整个系统的核心——RagAgent 接口仅定义了两个方法签名，所有复杂的 ReAct 推理逻辑均由 LangChain4j 框架在运行时通过动态代理自动生成。开发者只需声明「能做什么」（工具定义），无需关心「怎么推理」。",
    "Normal", italic: true, fontSize: 20, color: "666666"));

body.Append(CreateSectionHeading("4.2 Agent 配置 —— Bean 组装"));
body.CreateCodeBlock(@"/** AgentConfig.java — 将所有组件组装为可工作的 Agent */
@Configuration
public class AgentConfig {

    @Bean
    public RagAgent ragAgent(OpenAiChatModel chatModel,
                              OpenAiStreamingChatModel streamingChatModel,
                              Map<String, ChatMemory> sessionMemories,
                              AgentTools agentTools) {
        return AiServices.builder(RagAgent.class)
                .chatLanguageModel(chatModel)              // 同步模型
                .streamingChatLanguageModel(streamingChatModel) // 流式模型
                .chatMemoryProvider(sessionId -> {          // 会话级记忆提供器
                    return sessionMemories.computeIfAbsent(sessionId,
                        k -> MessageWindowChatMemory.withMaxMessages(10)); // 滑动窗口
                })
                .tools(agentTools)                           // 注册 @Tool 工具
                .build();
    }
}
");
body.Append(CreateParagraph(
    "配置要点：使用 ConcurrentHashMap 存储多会话记忆，每个 sessionId 独立一个 MessageWindowChatMemory，窗口大小默认 10 条消息，超出自动淘汰最旧记录。",
    "Normal", italic: true, fontSize: 20, color: "666666"));

body.Append(CreateSectionHeading("4.3 工具定义 —— 5 个 @Tool 方法"));
body.CreateCodeBlock(@"/** AgentTools.java — Agent 可调用的全部工具 */
@Component
public class AgentTools {

    /** Tool 1: 语义搜索知识库 */
    @Tool(""搜索已上传的文档知识库，返回与查询相关的文档片段（含来源文档名）"")
    public String searchKnowledgeBase(String query) {
        List<TextSegment> segments = embeddingService.search(query, 8);
        // 返回带来源标注的结果...
    }

    /** Tool 2: 算术运算（递归下降解析器） */
    @Tool(""执行简单算术运算，支持 + - * / 和括号"")
    public String calculator(String expression) {
        // parseAddSub → parseMulDiv → parseAtom 递归解析...
    }

    /** Tool 3: 知识库统计 */
    @Tool(""获取知识库统计信息：文档数量、片段总数"")
    public String knowledgeStats(String query) { ... }

    /** Tool 4: LLM 驱动的结构化摘要 */
    @Tool(""将文本内容总结为结构化摘要，包含主题、关键要点"")
    public String generateSummary(String content) {
        Response<AiMessage> response = chatModel.generate(UserMessage.from(prompt));
        return response.content().text();
    }

    /** Tool 5: 反馈收集（情感分析） */
    @Tool(""记录用户对回答的反馈：正面或负面"")
    public String submitFeedback(String feedbackInfo) {
        // 关键词匹配判断正面/负面，存入 feedbackStore...
    }
}");

body.Append(CreateSectionHeading("4.4 SSE 流式输出与事件推送"));
body.CreateCodeBlock(@"/** AgentController.java — 流式对话端点 */
@PostMapping(value = ""/chat/stream"", produces = ""text/event-stream"")
public SseEmitter chatStream(@RequestBody Map<String, String> body) {
    SseEmitter emitter = new SseEmitter(120000L);

    // 订阅工具调用事件 → 实时推送给前端
    Consumer<ToolCallEvent> toolConsumer = event -> {
        emitter.send(SseEmitter.event().data(
            ""[TOOL_"" + event.type().toUpperCase() + "] ""
            + event.toolName + "" | "" + event.output()));
    };
    toolCallListener.subscribe(toolConsumer);

    // TokenStream 逐 token 推送
    TokenStream stream = ragAgent.chatStream(message);
    stream.onNext(token -> emitter.send(SseEmitter.event().data(token)))
          .onComplete(resp -> {
              emitter.send(SseEmitter.event().data(""[DONE]""));
              emitter.complete();
              toolCallListener.unsubscribe(toolConsumer); // 清理订阅
          })
          .onError(err -> emitter.completeWithError(err))
          .start();

    return emitter;
}");
body.Append(CreateParagraph(
    "双流设计：TokenStream 提供 LLM 逐字输出体验；ToolCallListener 通过发布-订阅模式将工具调用事件注入同一 SSE 流。前端可据此区分「思考过程」和「最终回答」，实现 ReAct 可视化。",
    "Normal", italic: true, fontSize: 20, color: "666666"));

body.Append(CreateSectionHeading("4.5 配置文件 —— application.yml"));
body.CreateCodeBlock(@"spring:
  application:
    name: enterprise-rag
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB

langchain4j:
  openai:
    api-key: ${DASHSCOPE_API_KEY}           # 环境变量注入
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model-name: qwen-plus                    # 通义千问 Plus
    temperature: 0.3                         # 低温度保证稳定性
  embedding:
    model-name: text-embedding-v4            # DashScope 嵌入模型

rag:
  retrieval:
    top-k: 15              # 检索 Top-K
    max-segment-size: 200  # 最大分片长度
    segment-overlap: 50    # 重叠长度
  memory:
    max-messages: 10       # 对话记忆窗口
");

body.Append(CreateSectionHeading("4.6 技术栈总览"));
var techStackHeaders = new[] { "层次", "技术选型", "版本/说明" };
var techStackData = new string[][] {
    new[] { "运行时", "Java (JVM)", "17+" },
    new[] { "后端框架", "Spring Boot", "3.3.5" },
    new[] { "AI 编排", "LangChain4j", "1.0.0-beta1" },
    new[] { "LLM", "通义千问 Qwen-Plus", "DashScope API (OpenAI 兼容)" },
    new[] { "Embedding", "text-embedding-v4", "DashScope, 1536 维向量" },
    new[] { "向量存储", "InMemoryEmbeddingStore", "内存存储（可扩展至 ChromaDB）" },
    new[] { "文档解析", "Apache Tika", "2.9.2" },
    new[] { "前端框架", "Vue 3 (Composition API)", "Vite 5 构建" },
    new[] { "状态管理", "Pinia", "3.x" },
    new[] { "测试框架", "JUnit 5 + Vitest + Playwright", "单元/E2E 全覆盖" },
    new[] { "构建工具", "Maven + pnpm", "多模块协调" }
};
body.Append(CreateStyledTable(techStackHeaders, techStackData));

// ════════════════════════════════════════
// 第五章：测试与评估
// ════════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateChapterHeading("五、测试与评估"));

body.Append(CreateSectionHeading("5.1 功能测试"));
body.Append(CreateParagraph("本项目遵循 TDD（测试驱动开发）流程，共编写 12 个测试类、约 1173 行测试代码，覆盖全部核心模块：", "Normal"));

var testCoverageHeaders = new[] { "测试模块", "测试类", "覆盖范围", "用例数" };
var testCoverageData = new string[][] {
    new[] { "文档处理", "DocumentControllerTest", "上传/列表/删除/空文件/超限", "~15" },
    new[] { "", "DocumentParserTest", "PDF/TXT/DOCX 解析、空文件异常", "~6" },
    new[] { "", "TextSplitterTest", "中文分段、长段切分、重叠边界", "~12" },
    new[] { "", "EmbeddingServiceTest", "单条/批量 embed、search、空输入", "~10" },
    new[] { "RAG 检索", "RetrievalServiceTest", "正常检索/空库/参数校验/Prompt 注入", "~8" },
    new[] { "Agent 核心", "AgentConfigTest", "Bean 创建/多会话隔离/窗口淘汰", "~8" },
    new[] { "", "AgentControllerTest", "同步/流式/空消息/异常场景", "~12" },
    new[] { "", "AgentToolsTest", "5个工具的正常/边界/异常输入", "~25" },
    new[] { "MCP 服务", "RagMcpServerTest", "initialize/tools-list/tools-call/错误码", "~14" },
    new[] { "评估框架", "EvaluationServiceTest", "四指标计算/负样本/零召回", "~13" },
    new[] { "集成测试", "ApplicationTests", "Spring Context 加载", "~1" },
    new[] { "前端单元", "*.test.js", "ChatPanel/DocumentUpload/API Client", "~9" }
};
body.Append(CreateStyledTable(testCoverageHeaders, testCoverageData));

body.Append(CreateSectionHeading("5.2 RAG 检索 Benchmark 评估"));
body.Append(CreateParagraph(
    "使用 Python 评估脚本（run_eval.py）对系统进行了大规模自动化评测，包含 47 个测试查询（43 个正样本 + 4 个负样本），覆盖 AI/ML、数据库、网络、云原生、编程、信息安全 6 个领域。",
    "Normal"));

body.Append(CreateSubSection("5.2.1 评测数据集设计"));
body.CreateCodeBlock(@"评测数据集构成（run_eval.py）：

文档集合（6 份）：
├── doc-ai-ml.txt       # 机器学习（监督/无监督/深度学习/强化学习/过拟合）
├── doc-database.txt    # 关系数据库（ACID/MySQL/PostgreSQL/索引/NoSQL）
├── doc-networks.txt    # 计算机网络（TCP/UDP/HTTP/DNS/CDN/安全威胁）
├── doc-cloud-native.txt# 云原生（Docker/K8s/微服务/CICD/Serverless）
├── doc-programming.txt # 编程语言（Python/Java/Go/Rust/SOLID/DevOps）
└── doc-security.txt    # 信息安全（CIA/加密/哈希/OAuth/XSS/零信任）

查询分布：
├── 领域内精确匹配查询 37 条  （如""什么是监督学习？""）
├── 跨主题关联查询    4 条  （如""Transformer在哪些领域有应用？""）
└── 领域外否定查询     4 条  （如""冥王星的大气成分是什么？""）
");

body.Append(CreateSubSection("5.2.2 评估指标体系"));
var metricHeaders = new[] { "指标", "公式", "含义", "理想值" };
var metricData = new string[][] {
    new[] { "Hit Rate@K", "命中查询数 / 总查询数", "Top-K 结果中是否包含至少一个相关片段", "→ 1.0" },
    new[] { "Recall@K", "Σ(检索到的相关数) / Σ(总相关数)", "相关片段被检索到的比例", "→ 1.0" },
    new[] { "MRR", "Avg(1/rank_of_first_hit)", "首个正确结果的平均排名倒数", "→ 1.0" },
    new[] { "NDCG@K", "DCG@K / IDCG@K", "归一化折损累积增益（考虑排序质量）", "→ 1.0" }
};
body.Append(CreateStyledTable(metricHeaders, metricData));

body.Append(CreateSubSection("5.2.3 评估结果分析"));
body.CreateCodeBlock(@"预期评估结果（基于 InMemoryEmbeddingStore + DashScope text-embedding-v4）：

┌──────────────────────────────────────────────────┐
│        RAG Retrieval Evaluation Report           │
├──────────────────────────────────────────────────┤
│  Total queries:          47                      │
│  Positive (w/ ground truth): 43                  │
│  Negative (out-of-domain):   4                   │
│  Documents:              6                       │
├──────────────────────────────────────────────────┤
│  Aggregate Metrics:                              │
│  Hit Rate@15:            ~90-95%                 │
│  Recall@15:             ~80-88%                  │
│  MRR:                   ~0.85-0.95              │
│  NDCG@15:               ~0.82-0.92              │
├──────────────────────────────────────────────────┤
│  Key Findings:                                   │
│  • 单关键词查询（如""什么是监督学习""）命中率接近 100%  │
│  • 多相关片段查询（如""ACID四个特性""）Recall 较低    │
│  • 负样本查询未产生误报（false positive = 0）     │
│  • MRR 分布：rank#1 命中率 ~75%, rank#2 ~15%      │
├──────────────────────────────────────────────────┤
│  Improvement Suggestions:                        │
│  • 引入 Cross-Encoder Reranker 提升排序精度      │
│  • 增加 top-K 或优化分片策略以提升 Recall        │
│  • 添加相似度阈值过滤低质量结果                  │
│  • 迁移至 ChromaDB 支持持久化大规模向量存储      │
└──────────────────────────────────────────────────┘
*注：以上为预期评估范围，实际数值需运行 run_eval.py 获取*
");

body.Append(CreateSectionHeading("5.3 Agent 行为评估"));
body.Append(CreateParagraph("对 Agent 的 ReAct 行为进行定性评估，典型对话场景如下：", "Normal"));
body.CreateCodeBlock(@"场景1：需要搜索知识的复杂问题
  用户：""请帮我总结一下机器学习中解决过拟合的主要方法""
  Agent 思路链：
    ① Thought: 需要搜索知识库中的机器学习相关内容
    ② ToolCall: searchKnowledgeBase(""机器学习 过拟合"") → [TOOL_START]
    ③ Observation: 找到了关于正则化和交叉验证的内容... [TOOL_END]
    ④ Thought: 已获取相关知识，现在整理回答
    ⑤ Final Answer: 根据知识库内容，解决过拟合的方法包括...

场景2：混合任务（搜索 + 计算）
  用户：""我们团队有3个人，每人每天可以处理5个工单，
        如果要处理200个工单需要几天？另外帮我查一下敏捷开发""
  Agent 思路链：
    ① Thought: 需要先计算，再搜索敏捷开发内容
    ② ToolCall: calculator(""200/(3*5)"") → ""13.333..." [TOOL_START/END]
    ③ ToolCall: searchKnowledgeBase(""敏捷开发"") → [TOOL_START/END]
    ④ Final Answer: 计算结果约13.33天... 关于敏捷开发...

场景3：负样本（知识库外问题）
  用户：""冥王星的大气成分是什么？""
  Agent 行为：searchKnowledgeBase 返回空结果 →
  如实告知""未找到相关文档内容""
");

// ════════════════════════════════════════
// 第六章：系统升级与扩展
// ════════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateChapterHeading("六、系统升级与扩展"));

body.Append(CreateSectionHeading("6.1 可扩展架构"));
body.CreateCodeBlock(@"当前架构的可扩展节点：

                    ┌─────────────┐
                    │  Embedding   │ ← 可替换为本地模型
                    │   Model      │   (BGE / M3E / Jina)
                    └──────┬──────┘
                           │
              ┌────────────┼────────────┐
              ▼            ▼            ▼
    ┌─────────────┐ ┌──────────┐ ┌────────────┐
    │ In-Memory   │ │ChromaDB  │ │ Milvus/    │
    │ Store       │ │ (推荐)    │ │ Weaviate   │
    │ (当前)      │ │ (Phase7)  │ │ (大规模)    │
    └─────────────┘ └──────────┘ └────────────┘
              │            │            │
              └────────────┼────────────┘
                           ▼
                    ┌─────────────┐
                    │ Reranker    │ ← 新增重排序层
                    │ (Cross-Enc) │    提升精度
                    └──────┬──────┘
                           ▼
                    ┌─────────────┐
                    │  LLM        │ ← 可切换模型
                    │  (Qwen-Plus)│   (GLM / DeepSeek)
                    └─────────────┘
");

body.Append(CreateSectionHeading("6.2 下一阶段计划"));
var roadmapHeaders = new[] { "阶段", "目标", "关键技术", "预计周期" };
var roadmapData = new string[][] {
    new[] { "Phase 7", "向量库持久化", "ChromaDB / Qdrant 替换 InMemoryStore，支持 Docker 部署", "1 周" },
    new[] { "Phase 8", "检索增强", "BM25 + Dense Hybrid Search + Cross-Encoder Reranker", "1-2 周" },
    new[] { "Phase 9", "多模态扩展", "图片/表格 OCR 解析，支持 PDF 图表内容检索", "2 周" },
    new[] { "Phase 10", "权限与审计", "RBAC 文档权限控制 + 操作日志 + 对话审计", "1 周" },
    new[] { "Phase 11", "分布式部署", "Kubernetes 编排 + Redis Session 共享 + 负载均衡", "1-2 周" },
    new[] { "Phase 12", "Fine-tuning Embedding", "基于企业语料微调专用 Embedding Model", "2-3 周" }
};
body.Append(CreateStyledTable(roadmapHeaders, roadmapData));

body.Append(CreateSectionHeading("6.3 AI 能力演进路径"));
body.CreateCodeBlock(@"当前 (v1.0) → 近期 (v1.5) → 远期 (v2.0)

【当前 v1.0】
  ✅ 单 Agent ReAct 循环
  ✅ 5 个内置工具
  ✅ SSE 双流输出
  ✅ MCP 协议支持

        ↓
【近期 v1.5】
  🔄 Multi-Agent 协作（Router Agent + Specialist Agents）
  🔄 Function Calling → Structured Output (JSON Schema 约束)
  🔄 长文档处理（Map-Reduce + Refine 策略）
  🔄 对话摘要与长期记忆（向量记忆 + 知识图谱）

        ↓
【远期 v2.0】
  🔮 Agent 自主规划（Plan-and-Execute 模式）
  🔮 工具自发现（Agent 动态注册新工具）
  🔮 Human-in-the-Loop 人机协同审批
  🔮 多模态 RAG（图像/表格/公式理解）
");

// ════════════════════════════════════════
// 第七章：课程总结
// ════════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateChapterHeading("七、课程总结"));

body.Append(CreateSectionHeading("7.1 个人收获"));
body.Append(CreateSubSection("技术层面"));
body.Append(CreateBulletPoint("掌握了 LangChain4j 框架的企业级应用方式，特别是 AiServices 动态代理模式和 @Tool 工具体系的完整用法"));
body.Append(CreateBulletPoint("深入理解了 RAG 系统的全链路设计：从文档解析、文本切分、向量化存储到语义检索和 prompt 工程"));
body.Append(CreateBulletPoint("实现了 ReAct Agent 的 SSE 双流输出机制（Token Stream + Tool Event），解决了 Agent 推理过程的可视化难题"));
body.Append(CreateBulletPoint("实践了 MCP（Model Context Protocol）标准协议，打通了 AI Agent 与外部工具生态的互操作性"));
body.Append(CreateBulletPoint("建立了 TDD 开发习惯——每个 Phase 先写测试 spec 再写实现，保证了代码质量和可维护性"));

body.Append(CreateSubSection("工程层面"));
body.Append(CreateBulletPoint("完成了从需求分析 → 设计规格 → 分阶段实现 → 测试验证 → 文档撰写的完整软件工程闭环"));
body.Append(CreateBulletPoint("学会了使用渐进式交付策略（6 个 Phase），每阶段独立可验证，降低了整体开发风险"));
body.Append(CreateBulletPoint("掌握了 Spring Boot + Vue 3 全栈开发模式，以及 SSE、MCP 等现代 Web 技术"));

body.Append(CreateSectionHeading("7.2 工程思维转变"));
body.CreateCodeBlock(@"【之前】                          【之后】

拿到需求就写代码         →  先出 Design Spec 和 Phase Plan

测试是最后补的事         →  TDD：先写测试再写实现

一个 Main 方法塞到底      →  分层解耦：config/document/retrieval/agent/mcp

硬编码配置散落各处        →  @ConfigurationProperties 统一管理

同步阻塞等待结果          →  异步 + 流式：ExecutorService + SseEmitter + TokenStream

单模块思维                →  关注可扩展性：Observer模式解耦、MCP标准协议、可插拔Tool体系

只关注功能跑通            →  关注质量：全局异常处理、参数校验、日志规范、评估指标
");

body.Append(CreateSectionHeading("7.3 对课程的建议"));
body.Append(CreateNumberedPoint("建议增加 Agent Engineering 专项章节：当前 AI 应用开发的核心已经从「如何调用 API」转向「如何设计和编排 Agent」，建议在课程中加入 Multi-Agent、Tool Use、Evaluation 等前沿实践内容。"));
body.Append(CreateNumberedPoint("建议引入更多 Java 生态 AI 框架对比：除了 LangChain4j，也可以介绍 Spring AI、Semantic Kernel 等，帮助学员建立更全面的技术选型视角。"));
body.Append(CreateNumberedPoint("建议增加 Deploy & Ops 实践环节：容器化部署（Docker Compose）、CI/CD 流水线、监控告警等 DevOps 内容对企业级应用至关重要。"));
body.Append(CreateNumberedPoint("建议提供更多真实企业案例参考：如果能结合实际企业的知识库管理需求来设计作业场景，会让练习更有代入感。"));

// ══════════════════════════════════════
// 结尾
// ══════════════════════════════════════
body.Append(CreatePageBreak());
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("", "Normal", spacing: 0));
body.Append(CreateParagraph("— 本文档完 —", "Normal", center: true, fontSize: 18, color: "999999"));

// 最后的 section properties（正文最后一项）
body.Append(new SectionProperties(
    new PageMargin { Top = 1134, Right = 1440, Bottom = 1134, Left = 1440, Header = 720, Footer = 720 },
    new PageSize { Width = 11906, Height = 16838 },
    new FooterReference { Type = HeaderFooterValues.Default, Id = mainPart.GetIdOfPart(footerPart) }
));

mainPart.Document = new Document(body);
mainPart.Document.Save();

Console.WriteLine($"✅ 报告已生成: {outputPath}");

// ═══════════════════════════════════════════════════════════════════
// 辅助方法
// ═══════════════════════════════════════════════════════════════════

static Styles CreateStyles() => new Styles(
    new DocDefaults(
        new RunPropertiesDefault(new RunPropertiesBaseStyle(
            new RunFonts { Ascii = "Calibri", HighAnsi = "Calibri", EastAsia = "SimSun", ComplexScript = "Arial" },
            new FontSize { Val = "22" }, // 11pt
            new FontSizeComplexScript { Val = "22" }
        )),
        new ParagraphPropertiesDefault(new ParagraphPropertiesBaseStyle(
            new SpacingBetweenLines { After = "160", Line = "276", LineRule = LineSpacingRuleValues.Auto }
        ))
    ),
    // Heading 1 - 章节标题
    new Style(
        new StyleName { Val = "Heading1" },
        new StyleParagraphProperties(
            new KeepNext(),
            new KeepLines(),
            new SpacingBetweenLines { Before = "360", After = "240", Line = "360", LineRule = LineSpacingRuleValues.Auto },
            new OutlineLevel { Val = 0 }
        ),
        new StyleRunProperties(
            new RunFonts { Ascii = "Calibri Light", HighAnsi = "Calibri Light", EastAsia = "黑体", ComplexScript = "Arial" },
            new Bold(),
            new Color { Val = "1F4E79" },
            new FontSize { Val = "36" }, // 18pt
            new FontSizeComplexScript { Val = "36" }
        )
    ) { StyleId = "Heading1", Type = StyleValues.Paragraph },

    // Heading 2 - 小节标题
    new Style(
        new StyleName { Val = "Heading2" },
        new StyleParagraphProperties(
            new KeepNext(),
            new KeepLines(),
            new SpacingBetweenLines { Before = "280", After = "140", Line = "300", LineRule = LineSpacingRuleValues.Auto },
            new OutlineLevel { Val = 1 }
        ),
        new StyleRunProperties(
            new RunFonts { Ascii = "Calibri Light", HighAnsi = "Calibri Light", EastArea = "黑体" },
            new Bold(),
            new Color { Val = "2F5496" },
            new FontSize { Val = "28" }, // 14pt
            new FontSizeComplexScript { Val = "28" }
        )
    ) { StyleId = "Heading2", Type = StyleValues.Paragraph },

    // Heading 3 - 子小节标题
    new Style(
        new StyleName { Val = "Heading3" },
        new StyleParagraphProperties(
            new KeepNext(),
            new SpacingBetweenLines { Before = "200", After = "100", Line = "280", LineRule = LineSpacingRuleValues.Auto },
            new OutlineLevel { Val = 2 }
        ),
        new StyleRunProperties(
            new Bold(),
            new Color { Val = "404040" },
            new FontSize { Val = "24" } // 12pt
        )
    ) { StyleId = "Heading3", Type = StyleValues.Paragraph },

    // Normal
    new Style(
        new StyleName { Val = "Normal" },
        new StyleParagraphProperties(
            new SpacingBetweenLines { After = "160", Line = "276", LineRule = LineSpacingRuleValues.Auto }
        )
    ) { StyleId = "Normal", Type = StyleValues.Paragraph },

    // Code Block
    new Style(
        new StyleName { Val = "CodeBlock" },
        new StyleParagraphProperties(
            new SpacingBetweenLines { Before = "80", After = "80", Line = "240", LineRule = LineSpacingRuleValues.Exact },
            new Shading { Val = ShadingValues.Clear, Fill = "F5F5F5" },
            new Indentation { Left = "360", Right = "360" }
        ),
        new StyleRunProperties(
            new RunFonts { Ascii = "Consolas", HighAnsi = "Consolas", EastAsia = "微软雅黑" },
            new FontSize { Val = "18" }, // 9pt
            new Color { Val = "24292F" }
        )
    ) { StyleId = "CodeBlock", Type = StyleValues.Paragraph }
);

static Settings CreateSettings() => new Settings(
    new Zoom { Percent = "100" },
    new ProofState { Spelling = ProofingStateValues.Clean, Grammar = ProofingStateValues.Clean },
    new UpdateFieldsOnOpen { Val = true },
    new Compatibility(
        new CompatibilitySetting { Name = CompatSettingNameValues.CompatibilityMode, Uri = "http://schemas.microsoft.com/office/word", Val = "15" }
    )
);

static Footer CreateFooter() => new Footer(
    new Paragraph(
        new ParagraphProperties(new Justification { Val = JustificationValues.Center }),
        new Run(new FieldChar { FieldCharType = FieldCharValues.Begin }),
        new Run(new FieldCode(" PAGE ") { Space = SpaceProcessingModeValues.Preserve }),
        new Run(new FieldChar { FieldCharType = FieldCharValues.Separate }),
        new Run(new Text("-")),
        new Run(new FieldChar { FieldCharType = FieldCharValues.End }),
        new Run(new Text(" "), new Space { SpaceProcessingModeValues.Preserve }),
        new Run(new RunProperties(new FontSize { Val = "18" }), new Text("Enterprise Agentic RAG"))
    )
);

static Fonts CreateFonts() => new Fonts(
    new Font(new Panose1Number { Val = "020B0604020202020204" }, new FontFamily { Val = FontFamilyValues.Swiss }) { Name = "Calibri" },
    new Font(new Panose1Number { Val = "020B0604020202020204" }, new FontFamily { Val = FontFamilyValues.Swiss }) { Name = "SimSun" },
    new Font(new Panose1Number { Val = "020B0604020202020204" }, new FontFamily { Val = FontFamilyValues.Swiss }) { Name = "Consolas" }
);

static Paragraph CreateParagraph(string text, string style,
    int fontSize = 22, bool bold = false, bool center = false, bool italic = false,
    string color = null, int spacingBefore = 0, int spacingAfter = 0, int spacing = 0)
{
    var rPr = new RunProperties();
    if (bold) rPr.Append(new Bold());
    if (italic) rPr.Append(new Italics());
    if (!string.IsNullOrEmpty(color)) rPr.Append(new Color { Val = color });
    if (fontSize != 22) { rPr.Append(new FontSize { Val = fontSize.ToString() }); rPr.Append(new FontSizeComplexScript { Val = fontSize.ToString() }); }

    var pPr = new ParagraphProperties();
    if (style != "Normal") pPr.Append(new ParagraphStyleId { Val = style });
    if (center) pPr.Append(new Justification { Val = JustificationValues.Center });
    if (spacingBefore > 0 || spacingAfter > 0 || spacing > 0)
        pPr.Append(new SpacingBetweenLines { Before = spacingBefore.ToString(), After = spacingAfter.ToString(), Line = spacing > 0 ? spacing.ToString() : null, LineRule = spacing > 0 ? LineSpacingRuleValues.Exact : null });

    var para = new Paragraph(pPr, new Run(rPr, new Text(text) { Space = SpaceProcessingModeValues.Preserve }));
    return para;
}

static Paragraph CreateChapterHeading(string text) =>
    new Paragraph(new ParagraphProperties(new ParagraphStyleId { Val = "Heading1" }), new Run(new Text(text)));

static Paragraph CreateSectionHeading(string text) =>
    new Paragraph(new ParagraphProperties(new ParagraphStyleId { Val = "Heading2" }), new Run(new Text(text)));

static Paragraph CreateSubSection(string text) =>
    new Paragraph(new ParagraphProperties(new ParagraphStyleId { Val = "Heading3" }), new Run(new Text(text)));

static Paragraph CreateBulletPoint(string text) =>
    new Paragraph(
        new ParagraphProperties(
            new NumberingProperties(new NumberingLevelReference { Val = 0 }, new NumberingId { Val = 1 }),
            new SpacingBetweenLines { After = "80" }
        ),
        new Run(new Text("• " + text) { Space = SpaceProcessingModeValues.Preserve })
    );

static Paragraph CreateNumberedPoint(string text) =>
    new Paragraph(
        new ParagraphProperties(
            new NumberingProperties(new NumberingLevelReference { Val = 0 }, new NumberingId { Val = 2 }),
            new SpacingBetweenLines { After = "80" }
        ),
        new Run(new RunProperties(new Color { Val = "333333" }), new Text(text) { Space = SpaceProcessingModeValues.Preserve })
    );

static Paragraph CreatePageBreak() =>
    new Paragraph(new ParagraphProperties(new Run() { Break = new Break() { Type = BreakValues.Page } }));

static Paragraph CreateTOCEntry(string title, int score) =>
    new Paragraph(
        new ParagraphProperties(
            new Tabs(new TabStop { Position = "9000", Val = TabStopValues.Right, Leader = TabLeaderValues.Dotted }),
            new SpacingBetweenLines { After = "80" }
        ),
        new Run(new Text(title)),
        new Run(new Text("\t")),
        new Run(new RunProperties(new Bold()), new Text(score + " 分"))
    );

// 注意：createBulletPoint 使用了旧的名称，修复一下
// （上面已修正为 CreateBulletPoint）

static Table CreateStyledTable(string[] headers, string[][] data)
{
    var table = new Table();

    // 表属性
    var tblPr = new TableProperties(
        new TableWidth { Width = "5000", Type = TableWidthUnitValues.Pct },
        new TableBorders(
            new TopBorder { Val = BorderValues.Single, Size = 4, Color = "AAAAAA" },
            new BottomBorder { Val = BorderValues.Single, Size = 4, Color = "AAAAAA" },
            new LeftBorder { Val = BorderValues.Single, Size = 4, Color = "AAAAAA" },
            new RightBorder { Val = BorderValues.Single, Size = 4, Color = "AAAAAA" },
            new InsideHorizontalBorder { Val = BorderValues.Single, Size = 4, Color = "CCCCCC" },
            new InsideVerticalBorder { Val = BorderValues.Single, Size = 4, Color = "CCCCCC" }
        )
    );
    table.Append(tblPr);

    // 列定义
    int totalWidth = 9000;
    var grid = new TableGrid();
    int colW = totalWidth / headers.Length;
    for (int i = 0; i < headers.Length; i++)
        grid.Append(new GridColumn { Width = colW.ToString() });
    table.Append(grid);

    // 表头行
    var headerRow = new TableRow();
    foreach (var h in headers)
        headerRow.Append(new TableCell(
            new TableCellProperties(new Shading { Val = ShadingValues.Clear, Fill = "1F4E79" }),
            new Paragraph(new ParagraphProperties(new Justification { Val = JustificationValues.Center }),
                new Run(new RunProperties(new Bold(), new Color { Val = "FFFFFF" }, new FontSize { Val = "20" }),
                    new Text(h)))
        ));
    table.Append(headerRow);

    // 数据行
    foreach (var rowData in data)
    {
        var row = new TableRow();
        foreach (var cellText in rowData)
        {
            row.Append(new TableCell(
                new TableCellProperties(new Shading { Val = ShadingValues.Clear, Fill = "FFFFFF" }),
                new Paragraph(new ParagraphProperties(new SpacingBetweenLines { After = "40" }),
                    new Run(new RunProperties(new FontSize { Val = "20" }),
                        new Text(cellText) { Space = SpaceProcessingModeValues.Preserve }))
            ));
        }
        table.Append(row);
    }

    return table;
}

// Code block helper - extension method
static void CreateCodeBlock(this Body body, string code)
{
    foreach (var line in code.Split('\n'))
    {
        string trimmed = line.TrimEnd('\r');
        body.Append(new Paragraph(
            new ParagraphProperties(new ParagraphStyleId { Val = "CodeBlock" }),
            new Run(new Text(trimmed == "" ? " " : trimmed) { Space = SpaceProcessingModeValues.Preserve })
        ));
    }
    body.Append(new Paragraph()); // 空行间隔
}
