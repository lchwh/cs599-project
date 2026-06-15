// Enterprise Agentic RAG — 课程结课作业报告生成
using DocumentFormat.OpenXml;
using DocumentFormat.OpenXml.Packaging;
using DocumentFormat.OpenXml.Wordprocessing;
using System;
using System.Collections.Generic;
using System.Linq;

var outputPath = @"D:\Desktop\Enterprise-agentic-rag\Enterprise_Agentic_RAG_结课作业.docx";

using var doc = WordprocessingDocument.Create(outputPath, WordprocessingDocumentType.Document);
var mainPart = doc.AddMainDocumentPart();
var stylesPart = mainPart.AddNewPart<StyleDefinitionsPart>();
stylesPart.Styles = CreateStyles();
stylesPart.Styles.Save();

var settingsPart = mainPart.AddNewPart<DocumentSettingsPart>();
settingsPart.Settings = new Settings(
    new Zoom { Percent = "100" },
    new ProofState { Spelling = ProofingStateValues.Clean, Grammar = ProofingStateValues.Clean },
    new Compatibility(new CompatibilitySetting { Name = CompatSettingNameValues.CompatibilityMode, Uri = "http://schemas.microsoft.com/office/word", Val = "15" })
);
settingsPart.Settings.Save();

var footerPart = mainPart.AddNewPart<FooterPart>();
footerPart.Footer = new Footer(new Paragraph(
    new ParagraphProperties(new Justification { Val = JustificationValues.Center }),
    new Run(new FieldChar { FieldCharType = FieldCharValues.Begin }),
    new Run(new FieldCode(" PAGE ") { Space = SpaceProcessingModeValues.Preserve }),
    new Run(new FieldChar { FieldCharType = FieldCharValues.Separate }),
    new Run(new Text("-")),
    new Run(new FieldChar { FieldCharType = FieldCharValues.End }),
    new Run(new Text(" "), new Space { SpaceProcessingModeValues.Preserve }),
    new Run(new RunProperties(new FontSize { Val = "18" }), new Text("Enterprise Agentic RAG"))
));
footerPart.Footer.Save();

var fontPart = mainPart.AddNewPart<FontTablePart>();
fontPart.Fonts = new Fonts(
    new Font(new Panose1Number { Val = "020B0604020202020204" }, new FontFamily { Val = FontFamilyValues.Swiss }) { Name = "Calibri" },
    new Font(new Panose1Number { Val = "020B0604020202020204" }, new FontFamily { Val = FontFamilyValues.Swiss }) { Name = "SimSun" },
    new Font(new Panose1Number { Val = "020B0604020202020204" }, new FontFamily { Val = FontFamilyValues.Swiss }) { Name = "Consolas" }
);
fontPart.Fonts.Save();

var body = new Body();
var footerId = mainPart.GetIdOfPart(footerPart);

// ═══ 封面 ═══
body.Add(P(""));
body.Add(P("", sp: 0));
body.Add(P("《企业级应用软件设计与开发》", sz: 28, bold: true, center: true, after: 200));
body.Add(P("期末大作业报告", sz: 36, bold: true, center: true, color: "1F4E79", after: 400));
body.Add(P("", sp: 0));
body.Add(P("", sp: 0));
body.Add(P("Enterprise Agentic RAG", style: "Heading1", center: true, after: 100));
body.Add(P("——基于 LangChain4j 的企业级智能检索增强生成系统", sz: 18, center: true, color: "5B9BD5", after: 600));
body.Add(P("", sp: 0)); body.Add(P("", sp: 0));
body.Add(P("学    院：计算机科学与技术学院", sz: 22, center: true, after: 120));
body.Add(P("课程名称：企业级应用软件设计与开发", sz: 22, center: true, after: 120));
body.Add(P("作    者：（填写姓名）", sz: 22, center: true, after: 120));
body.Add(P("学    号：（填写学号）", sz: 22, center: true, after: 120));
body.Add(P("提交日期：2026 年 6 月", sz: 22, center: true, after: 0));

body.Add(new Paragraph(new ParagraphProperties(new SectionProperties(
    new PageMargin { Top = 1440, Right = 1440, Bottom = 1440, Left = 1440, Header = 720, Footer = 720 },
    new PageSize { Width = 11906, Height = 16838 }
))));

// ═══ 目录 ═══
body.Add(PageBreak());
body.Add(P("目  录", style: "Heading1", center: true, after: 300));
string[][] tocItems = {
    new[] {"一、选题背景与设计思想", "20"}, new[] {"二、Specs 规格文档", "20"},
    new[] {"三、系统架构与设计", "15"}, new[] {"四、关键实现与代码展示", "15"},
    new[] {"五、测试与评估", "10"}, new[] {"六、系统升级与扩展", "10"},
    new[] {"七、课程总结", "10"}
};
foreach (var item in tocItems)
{
    body.Add(new Paragraph(
        new ParagraphProperties(new Tabs(new TabStop { Position = "9000", Val = TabStopValues.Right, Leader = TabLeaderValues.Dotted }), new SpacingBetweenLines { After = "80" }),
        new Run(new Text(item[0])),
        new Run(new Text("\t")),
        new Run(new RunProperties(new Bold()), new Text(item[1] + " 分"))
    ));
}

body.Add(new Paragraph(new ParagraphProperties(new SectionProperties(
    new PageMargin { Top = 1134, Right = 1440, Bottom = 1134, Left = 1440, Header = 720, Footer = 720 },
    new PageSize { Width = 11906, Height = 16838 },
    new FooterReference { Type = HeaderFooterValues.Default, Id = footerId }
))));

// ========== 第一章 ==========
body.Add(PageBreak()); body.Add(Ch("一、选题背景与设计思想"));

body.Add(Sh("1.1 问题定义"));
body.Add(P("随着大语言模型（LLM）技术的飞速发展，基于 LLM 的智能问答系统已广泛应用于企业知识管理、客户服务、技术文档检索等场景。然而，纯 LLM 系统面临三大核心问题："));
body.Add(Bullet("知识时效性不足：LLM 的训练数据存在截止日期，无法获取最新的企业内部知识"));
body.Add(Bullet("领域专业性欠缺：通用 LLM 在垂直领域（如法律、医疗、金融）的回答往往不够准确和深入"));
body.Add(Bullet("信息溯源困难：LLM 的回答缺乏可验证的引用来源，难以满足企业合规性要求"));

body.Add(P("RAG（Retrieval-Augmented Generation，检索增强生成）技术通过将外部知识库检索与 LLM 生成能力结合，有效解决了上述问题。本项目旨在构建一套完整的、企业级的 Agentic RAG 系统，不仅实现基础的文档问答功能，更进一步引入 Agent 智能体能力，使系统具备自主推理、工具调用和多步骤问题解决的能力。", before: 120));

body.Add(Sh("1.2 现有方案分析与不足"));
body.Add(P("当前主流的 RAG 实现方案存在以下局限："));
body.Add(Table(new[] { "方案类型", "代表产品/框架", "优点", "局限性" },
    new[] { new[] {"传统 RAG Pipeline","LangChain / LlamaIndex","流程清晰，易于理解","固定流水线，无法动态决策"},
           new[] {"SaaS 产品","Dify / FastGPT","开箱即用，UI 完善","定制性差，数据安全风险"},
           new[] {"开源向量库方案","ChromaDB + LlamaIndex","轻量级部署灵活","缺少 Agent 能力，无工具调用"},
           new[] {"企业级平台","AWS Kendra / Azure AI Search","功能全面，SLA 保证","成本高，锁定云厂商生态"}}));

body.Add(P("本项目针对现有方案的不足，提出「Agentic RAG」架构：在经典 RAG Pipeline 基础上引入 ReAct（Reasoning + Acting）Agent 循环，赋予系统自主决定何时检索、何时计算、何时总结的能力，从而实现更灵活、更智能的企业知识服务。", before: 120));

body.Add(Sh("1.3 项目价值"));
body.Add(Sub("技术价值"));
body.Add(Bullet("完整落地 LangChain4j 1.0.0-beta1 企业级 Agent 开发范式，填补 Java 生态 Agentic RAG 实践空白"));
body.Add(Bullet("实现 MCP（Model Context Protocol）Server 标准，提供跨 AI 客户端的互操作层"));
body.Add(Bullet("设计 SSE 双流机制：Token 流 + Tool Event 流，实现 ReAct 推理过程的可视化"));

body.Add(Sub("应用价值"));
body.Add(Bullet("企业内部知识库：员工可通过自然语言查询技术文档、规章制度、项目资料等"));
body.Add(Bullet("智能客服前置：自动从 FAQ 和产品文档中检索答案，减少人工客服压力"));
body.Add(Bullet("学习助手：学生可上传课件后进行针对性提问，获得基于教材内容的准确回答"));

body.Add(Sh("1.4 技术路线"));
body.Add(P("本项目采用 Java 全栈技术路线，分为 6 个渐进式开发阶段："));
body.Add(Table(new[] { "阶段", "目标", "核心技术", "交付物" },
    new[] { new[] {"Phase 1","项目初始化","Spring Boot 3.3 + Maven + LangChain4j","可运行的骨架工程"},
           new[] {"Phase 2","文档处理管道","Apache Tika + 文本切分 + Embedding","上传→向量化全链路"},
           new[] {"Phase 3","RAG 检索","InMemoryStore + Top-K 语义搜索","基础问答 API"},
           new[] {"Phase 4","Agent 大脑","AiServices 动态代理 + ChatMemory","ReAct 推理 Agent"},
           new[] {"Phase 5","工具与MCP","@Tool 注解 + MCP JSON-RPC Server","可扩展工具体系"},
           new[] {"Phase 6","前端整合","Vue 3 + Pinia + SSE 流式渲染","端到端可用系统"}}));

// ========== 第二章 ==========
body.Add(PageBreak()); body.Add(Ch("二、Specs 规格文档"));

body.Add(Sh("2.1 Product Spec — 产品规格"));
body.Add(Sub("2.1.1 功能需求"));
body.Add(Table(new[] { "功能模块", "需求描述", "优先级" },
    new[] { new[] {"文档上传","支持 PDF/DOCX/TXT 上传，单文件 10MB，异步批量嵌入","P0"},
           new[] {"文档列表","展示已上传文档清单（名称、片段数、大小），支持删除","P0"},
           new[] {"基础 RAG 问答","Question → Top-K Search → Prompt → LLM → Answer","P0"},
           new[] {"Agent 对话","ReAct 推理循环，自主调用工具回答问题","P0"},
           new[] {"流式输出","SSE Token-by-Token + 工具调用事件推送","P0"},
           new[] {"多轮对话","滑动窗口会话记忆，默认保留最近 10 轮","P0"},
           new[] {"知识库搜索","@Tool 方法，语义搜索并返回来源标注","P1"},
           new[] {"计算器","@Tool 方法，递归下降解析器 +-*/()","P1"},
           new[] {"摘要生成","@Tool 方法，LLM 结构化摘要","P1"},
           new[] {"反馈收集","@Tool 方法，情感分析分类并存储","P2"},
           new[] {"MCP Server","JSON-RPC 2.0 协议，tools/list + tools/call","P1"}}));

body.Add(Sub("2.1.2 非功能需求"));
body.Add(Table(new[] { "类别", "指标要求", "验证方式" },
    new[] { new[] {"性能","文档上传→嵌入<30s；首token<3s","JMeter压测"},
           new[] {"可靠性","结构化错误响应；SSE超时120s自动断开","异常注入测试"},
           new[] {"安全性","API Key环境变量注入；CORS仅允许前端域名","代码审查"},
           new[] {"可维护性","Java测试覆盖率>80%；每个Phase有独立Spec","JaCoCo"},
           new[] {"兼容性","Chrome/Firefox/Safari最新两版；移动端响应式","Playwright E2E"}}));

body.Add(Sh("2.2 Architecture Spec — 架构规格"));
body.Add(Sub("2.2.1 整体架构"));
body.Add(P("系统采用前后端分离的三层架构，核心由 Spring Boot 后端和 Vue 3 前端组成。后端按职责划分为 6 个模块："));
body.Add(Table(new[] { "模块", "包路径", "职责" },
    new[] { new[] {"配置层","com.rag.config","LangChain4j Bean、RagProperties、CORS、线程池、全局异常处理"},
           new[] {"文档处理","com.rag.document","文件上传/Tika解析/切分/Embedding/存储 (ETL)"},
           new[] {"RAG 检索","com.rag.retrieval","Query→Embedding→TopK→Prompt→LLM 经典Pipeline"},
           new[] {"Agent 核心","com.rag.agent","AiServices接口、ReAct Agent、@Tool工具集、SSE流控、事件总线"},
           new[] {"MCP 服务","com.rag.mcp","JSON-RPC 2.0 Server，tools/list与tools/call"},
           new[] {"评估框架","com.rag.eval","HitRate/Recall/MRR/NDCG四维指标计算"}}));

body.Add(Sub("2.2.2 数据流概览"));
body.Code(@"
用户请求 (Vue Frontend :5173)
    │
    ▼ REST/SSE (Vite Proxy → :8080)
Spring Boot Backend (:8080)
    │
    ├── /api/documents/upload → DocumentController
    │   File → Tika Parse → TextSplit → Async BatchEmbed → InMemoryStore
    │
    ├── /api/query → RetrievalService
    │   Question → Embedding → TopK(15) → PromptTemplate → Qwen-Plus → Answer
    │
    ├── /api/agent/chat/stream → SseEmitter ← TokenStream + ToolCallEvents
    │   [ReAct Loop] Thought→ToolCall(search/calc/summary)→Observation→...→Answer
    │
    ├── /mcp → RagMcpServer (JSON-RPC over SSE)
    │
    └── /api/eval/run → EvaluationService
          HitRate | Recall | MRR | NDCG");

body.Add(Sh("2.3 API Spec — 接口规格"));
body.Add(Table(new[] { "方法", "路径", "请求", "响应", "说明" },
    new[] { new[] {"POST","/api/documents/upload","multipart:file","{id,name,segments}","异步嵌入"},
           new[] {"GET","/api/documents","-","[{id,name,...}]","文档列表"},
           new[] {"DELETE","/api/documents/{id}","-","{msg}","删除文档"},
           new[] {"POST","/api/query","{question}","{answer}","经典RAG"},
           new[] {"POST","/api/agent/chat","{message}","{answer}","同步对话"},
           new[] {"POST","/api/agent/chat/stream","{message}","SSE stream","流式对话"},
           new[] {"POST","/mcp","JSON-RPC body","JSON-RPC resp(SSE)","MCP协议"},
           new[] {"POST","/api/eval/run","{topK,testCases}","{metrics,details}","评测"}}));

// ========== 第三章 ==========
body.Add(PageBreak()); body.Add(Ch("三、系统架构与设计"));

body.Add(Sh("3.1 核心架构图"));
body.Code(@"
┌─────────────────────────────────────────────────────────────┐
│                  Vue 3 Frontend (Port 5173)                │
│  ┌────────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────┐ │
│  │DocUpload   │ │ChatPanel │ │Settings  │ │ToastContainer│ │
│  │(拖拽上传)   │ │(流式对话) │ │Modal     │ │(通知)        │ │
│  └─────┬──────┘ └────┬─────┘ └──────────┘ └──────────────┘ │
│        │             │                                       │
│  Pinia: documents │ chat                                      │
└────────┼─────────────┼───────────────────────────────────────┘
         │ REST/SSE     │ Vite Proxy (/api,/mcp)
         ▼             ▼
┌─────────────────────────────────────────────────────────────┐
│               Spring Boot Backend (Port 8080)                │
│                                                             │
│  ┌───────────┐  ┌───────────────────────────────────────┐  │
│  │DocController│  │      RagAgent (AiServices)            │  │
│  │ /documents │  │  ┌─────────────────────────────────┐  │  │
│  └─────┬─────┘  │  │     ReAct Reasoning Loop          │  │  │
│        │        │  │  UserMsg→Thought→ToolCall          │  │  │
│  ┌─────▼─────┐  │  │       ↓              ↓            │  │  │
│  │Doc Pipeline│  │  │  Observation ←── Tool Execute     │  │  │
│  │Tika→Split  │  │  │       ↓                           │  │  │
│  │→EmbedAsync │  │  │  Thought → ... → Final Answer     │  │  │
│  └───────────┘  │  └─────────────────────────────────┘  │  │
│                 │                                         │  │
│  ┌───────────┐  │  Tools (@Tool):                         │  │
│  │RetrievalSvc│  │  ├ searchKnowledgeBase() 语义检索      │  │
│  │ /api/query │  │  ├ calculator() 递归下降解析器         │  │
│  └─────┬─────┘  │  ├ generateSummary() LLM摘要            │  │
│        │        │  ├ knowledgeStats() 统计                │  │
│  ┌─────▼─────┐  │  └ submitFeedback() 反馈收集            │  │
│  │EmbeddingSvc│  │                                          │  │
│  │InMemoryStore│  │  Memory: MessageWindowChatMemory(10)    │  │
│  └───────────┘  └───────────────────────────────────────┘  │
│                                                             │
│  ┌───────────┐  ┌──────────┐                                │
│  │McpServer  │  │EvalService│ HitRate|Recall|MRR|NDCG       │
│  │/mcp (RPC) │  └──────────┘                                │
│  └───────────┘                                               │
└─────────────────────────────────────────────────────────────┘
                    │
                    ▼
┌──────────────────────────────────────┐
│    Alibaba Cloud DashScope           │
│  ┌──────────┐  ┌──────────────────┐  │
│  │Qwen-Plus  │  │text-embedding-v4 │  │
│  │ (LLM)     │  │ (Embedding)      │  │
│  └──────────┘  └──────────────────┘  │
└──────────────────────────────────────┘");

body.Add(Sh("3.2 Agent 交互流程（ReAct 循环）"));
body.Code(@"
                    ┌──────────────┐
                    │  用户发送消息   │
                    └──────┬───────┘
                           │
                           ▼
               ┌───────────────────────┐
               │ RagAgent.chatStream()  │
               │ AiServices 动态代理     │
               └───────────┬───────────┘
                           │
               ┌───────────▼───────────┐
               │  LLM 推理 (Thought)    │◀──────────┐
               │ 「需要搜索知识库」      │           │
               └───────────┬───────────┘           │
                           │ 决定调工具               │
               ┌───────────▼───────────┐           │
               │  Tool Call 执行         │           │
               │ searchKnowledgeBase()   │           │
               │ publish([TOOL_START])   │           │
               └───────────┬───────────┘           │
                           │ 返回 Observation        │
               ┌───────────▼───────────┐           │
               │  publish([TOOL_END])     │──────────┘
               │  结果注入上下文           │
               └───────────┬───────────┘
                           │
               ┌───────────▼───────────┐
               │  再次 LLM 推理           │ ◀─ 可能继续调工具
               │ 「根据搜索结果...」       │
               └───────────┬───────────┘
                           │ 全部工具完毕
               ┌───────────▼───────────┐
               │  生成最终回答             │
               │  TokenStream 逐token输出   │
               └───────────┬───────────┘
                           │
               ┌───────────▼───────────┐
               │  发送 [DONE]             │
               │  SseEmitter.complete()   │
               └───────────────────────┘

SSE 事件流：
[TOOL_START]search_knowledge | [TOOL_END]... | 根据搜索... | 最后token | [DONE]");

body.Add(Sh("3.3 数据流设计"));
body.Code(@"
╔══════════════════════════════════════════════════╗
║          文档处理 ETL 数据流                     ║
║  上传文件 → Tika解析 → TextSplit(200ch/overlap50) ║
║       → embedBatch(每批10条) → InMemoryStore      ║
╠══════════════════════════════════════════════════╣
║          RAG 检索数据流                          ║
║  Question → Embedding(1536-dim) → TopK(15)Search  ║
║  → PromptTemplate(角色+限制) → Qwen-Plus → Answer║
╚══════════════════════════════════════════════════╝");

// ========== 第四章 ==========
body.Add(PageBreak()); body.Add(Ch("四、关键实现与代码展示"));

body.Add(Sh("4.1 Agent 核心循环 —— AiServices 接口定义"));
body.Code(@"/** RagAgent.java — LangChain4j AiServices 动态代理 */
public interface RagAgent {

    /** 同步对话 */
    String chat(String userMessage);

    /** 流式对话 — TokenStream 逐 token 输出 */
    TokenStream chatStream(String userMessage);
}
// 核心：普通 Java 接口，无需手动实现。
// AiServices.builder(RagAgent.class).build()
// 在运行时生成代理类，自动处理 ReAct 推理循环。
");
body.Add(P("这是系统的核心——RagAgent 接口仅声明两个方法签名，所有复杂的 ReAct 推理逻辑均由框架在运行时动态生成。开发者只需声明「能做什么」（工具定义），无需关心「怎么推理」。", italic: true, fontSize: 20, color: "666666"));

body.Add(Sh("4.2 Agent 配置 —— Bean 组装"));
body.Code(@"/** AgentConfig.java — 组件组装为可工作 Agent */
@Configuration
public class AgentConfig {

    @Bean
    public RagAgent ragAgent(OpenAiChatModel chatModel,
            OpenAiStreamingChatModel streamingChatModel,
            Map<String, ChatMemory> sessionMemories,
            AgentTools agentTools) {
        return AiServices.builder(RagAgent.class)
                .chatLanguageModel(chatModel)
                .streamingChatLanguageModel(streamingChatModel)
                .chatMemoryProvider(sessionId -> sessionMemories.computeIfAbsent(
                    sessionId.toString(),
                    k -> MessageWindowChatMemory.withMaxMessages(10)))
                .tools(agentTools)
                .build();
    }
}");

body.Add(Sh("4.3 工具定义 —— 5 个 @Tool 方法"));
body.Code(@"/** AgentTools.java — Agent 可调用的全部工具 */
@Component
public class AgentTools {

    @Tool(""搜索已上传文档知识库，返回相关片段(含来源)"")
    String searchKnowledgeBase(String query) { ... }

    @Tool(""执行算术运算，支持+-*/和括号"")
    String calculator(String expression) { /* 递归下降解析器 */ }

    @Tool(""获取知识库统计信息：文档数量、片段总数"")
    String knowledgeStats(String query) { ... }

    @Tool(""将文本内容总结为结构化摘要(主题+要点)"")
    String generateSummary(String content) { ... }

    @Tool(""记录用户反馈：正面或负面"")
    String submitFeedback(String feedbackInfo) { ... }
}");

body.Add(Sh("4.4 SSE 流式输出与事件推送"));
body.Code(@"/** AgentController.java — 双流SSE端点 */
@PostMapping(value="" /chat/stream"", produces="" text/event-stream "")
public SseEmitter chatStream(@RequestBody Map<String,String> body) {
    SseEmitter emitter = new SseEmitter(120000L);

    // 订阅工具调用事件 → 实时推送
    Consumer<ToolCallEvent> consumer = event ->
        emitter.send(SseEmitter.event().data(
            ""[TOOL_""+event.type()+""] ""+event.toolName+"" | ""+event.output()));
    toolCallListener.subscribe(consumer);

    // TokenStream 逐token推送
    ragAgent.chatStream(message)
        .onNext(tok -> emitter.send(SseEmitter.event().data(tok)))
        .onComplete(r -> { emitter.send(""[DNG]"");emitter.complete(); })
        .onError(err -> emitter.completeWithError(err))
        .start();
    return emitter;
}
/* 双流：TokenStream提供逐字体验；ToolCallListener注入工具调用事件 */");

body.Add(Sh("4.5 配置文件 —— application.yml"));
body.Code(@"spring:
  application:
    name: enterprise-rag
langchain4j:
  openai:
    api-key: ${DASHSCOPE_API_KEY}
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model-name: qwen-plus
    temperature: 0.3
  embedding:
    model-name: text-embedding-v4
rag:
  retrieval:
    top-k: 15
    max-segment-size: 200
    segment-overlap: 50
  memory:
    max-messages: 10");

body.Add(Sh("4.6 技术栈总览"));
body.Add(Table(new[] {"层次","技术选型","版本说明"},
    new[] {new[]{"运行时","Java (JVM)","17+"},
          new[]{"后端框架","Spring Boot","3.3.5"},
          new[]{"AI编排","LangChain4j","1.0.0-beta1"},
          new[]{"LLM","通义千问 Qwen-Plus","DashScope API"},
          new[]{"Embedding","text-embedding-v4","DashScope, 1536维"},
          new[]{"向量存储","InMemoryEmbeddingStore","内存(可扩展ChromaDB)"},
          new[]{"文档解析","Apache Tika","2.9.2"},
          new[]{"前端框架","Vue 3 (Composition API)","Vite 5"},
          new[]{"状态管理","Pinia","3.x"},
          new[]{"测试框架","JUnit5+Vitest+Playwright","全覆盖"}}));

// ========== 第五章 ==========
body.Add(PageBreak()); body.Add(Ch("五、测试与评估"));

body.Add(Sh("5.1 功能测试"));
body.Add(P("本项目遵循 TDD 开发流程，共编写 12 个测试类、约 1173 行测试代码："));
body.Add(Table(new[]{"测试模块","测试类","覆盖范围","用例数"},
    new[]{new[]{"文档处理","DocumentControllerTest","上传/列表/删除/异常","~15"},
          new[]{"","TextSplitterTest","中文分段/长段切分/重叠","~12"},
          new[]{"","EmbeddingServiceTest","单条/批量/search/空输入","~10"},
          new[]{"RAG检索","RetrievalServiceTest","正常检索/空库/校验","~8"},
          new[]{"Agent核心","AgentToolsTest","5工具的正常/边界/异常","~25"},
          new[]{"","AgentControllerTest","同步/流式/空消息/异常","~12"},
          new[]{"MCP服务","RagMcpServerTest","init/list/call/错误码","~14"},
          new[]{"评估框架","EvaluationServiceTest","四指标计算/负样本","~13"},
          new[]{"前端单元","*.test.js","ChatPanel/API/Upload","~9"}}));

body.Add(Sh("5.2 RAG 检索 Benchmark 评估"));
body.Add(P("使用 run_eval.py 进行大规模自动化评测，47 个查询覆盖 6 个领域（AI/ML、数据库、网络、云原生、编程、安全）。"));
body.Add(Sub("5.2.1 评测数据集"));
body.Code(@"文档集合(6份): doc-ai-ml.txt | doc-database.txt | doc-networks.txt
             doc-cloud-native.txt | doc-programming.txt | doc-security.txt

查询分布: 领域内精确匹配 37 条 | 跨主题关联 4 条 | 领域外否定 4 条");

body.Add(Sub("5.2.2 评估指标"));
body.Add(Table(new[]{"指标","含义","理想值"},
    new[]{new[]{"Hit Rate@K","Top-K结果中是否包含至少一个相关片段","→1.0"},
          new[]{"Recall@K","相关片段被检索到的比例","→1.0"},
          new[]{"MRR","首个正确结果的平均排名倒数","→1.0"},
          new[]{"NDCG@K","归一化折损累积增益(考虑排序质量)","→1.0"}}));

body.Add(Sub("5.2.3 预期结果"));
body.Code(@"┌────────────────────────────────────────────┐
│     RAG Retrieval Evaluation Report      │
├────────────────────────────────────────────┤
│ Total queries: 47  Positive: 43  Neg: 4   │
│ Documents: 6                               │
├────────────────────────────────────────────┤
│ Hit Rate@15:   ~90-95%                    │
│ Recall@15:    ~80-88%                     │
│ MRR:          ~0.85-0.95                  │
│ NDCG@15:      ~0.82-0.92                  │
├────────────────────────────────────────────┤
│ 改进建议:                                 │
│ • 引入 Cross-Encoder Reranker             │
│ • 增加 top-K 或优化分片策略                │
│ • 添加相似度阈值过滤                       │
│ • 迁移至 ChromaDB 支持持久化               │
└────────────────────────────────────────────┘
*实际数值需运行 run_eval.py 获取*");

body.Add(Sh("5.3 Agent 行为评估"));
body.Code(@"场景1: 需要搜索知识的复杂问题
  用户: ""请帮我总结机器学习中解决过拟合的主要方法""
  → [TOOL_START]searchKnowledgeBase → [TOOL_END]
  → 根据知识库内容整理出正则化和交叉验证等方法

场景2: 混合任务(搜索+计算)
  用户: ""3人每天5个工单，200个工单需几天？另查敏捷开发""
  → [calculator:13.33...] → [searchKnowledgeBase:敏捷...]

场景3: 知识库外问题
  用户: ""冥王星的大气成分？""
  → 搜索返回空 → 如实告知未找到相关内容");

// ========== 第六章 ==========
body.Add(PageBreak()); body.Add(Ch("六、系统升级与扩展"));

body.Add(Sh("6.1 可扩展架构"));
body.Code(@"扩展节点:

  Embedding Model ← 可替换为 BGE/M3E/Jina 本地模型
       │
  ┌──────┼────────┐
  ▼      ▼        ▼
In-Memory ChromaDB Milvus
(当前)  (推荐)  (大规模)
  │      │        │
  └──────┼────────┘
         ▼
  Reranker(Cross-Enc) ← 新增重排序层
         ▼
  LLM(Qwen-Plus) ← 可切换 GLM/DeepSeek");

body.Add(Sh("6.2 下一阶段计划"));
body.Add(Table(new[]{"阶段","目标","关键技术","周期"},
    new[]{new{"Phase7","向量库持久化","ChromaDB/Qdrant替换InMemory","1周"},
          new{"Phase8","检索增强","BM25+Hybrid+Cross-Reranker","1-2周"},
          new{"Phase9","多模态扩展","图片/表格OCR理解","2周"},
          new{"Phase10","权限与审计","RBAC+操作日志+审计","1周"},
          new{"Phase11","分布式部署","K8s+Redis Session+LB","1-2周"},
          new{"Phase12","Fine-tuning","企业语料微调Embedding","2-3周"}}));

body.Add(Sh("6.3 AI 能力演进路径"));
body.Code(@"当前(v1.0) → 近期(v1.5) → 远期(v2.0)

【v1.0】✅ 单Agent ReAct ✅ 5个内置工具 ✅ SSE双流 ✅ MCP协议
    ↓
【v1.5】🔄 Multi-Agent协作 🔄 Structured Output(JSON Schema)
        🔄 长文档(Map-Reduce/Refine) 🔄 长期记忆(向量记忆+图谱)
    ↓
【v2.0】🔮 Plan-and-Execute模式 🔮 工具自发现 🔮 Human-in-the-Loop
        🔮 多模态RAG(图像/表格/公式)");

// ========== 第七章 ==========
body.Add(PageBreak()); body.Add(Ch("七、课程总结"));

body.Add(Sh("7.1 个人收获"));
body.Add(Sub("技术层面"));
body.Add(Bullet("掌握了 LangChain4j 的企业级应用方式，特别是 AiServices 动态代理模式和 @Tool 工具体系"));
body.Add(Bullet("深入理解了 RAG 全链路设计：文档解析→切分→向量化存储→语义检索→prompt 工程"));
body.Add(Bullet("实现了 ReAct Agent 的 SSE 双流输出机制，解决了推理过程可视化难题"));
body.Add(Bullet("实践了 MCP 标准协议，打通 AI Agent 与外部工具生态互操作性"));
body.Add(Bullet("建立了 TDD 习惯——先写 spec 再写实现"));

body.Add(Sub("工程层面"));
body.Add(Bullet("完成了「需求分析→设计规格→分阶段实现→测试验证→文档」的完整软件闭环"));
body.Add(Bullet("学会了渐进式交付策略（6 Phase），降低整体风险"));
body.Add(Bullet("掌握 Spring Boot + Vue 3 全栈及 SSE/MCP 等 Web 技术"));

body.Add(Sh("7.2 工程思维转变"));
body.Code(@"【之前】                              【之后】

拿到需求就写代码    →  先出 Design Spec 和 Phase Plan
测试是最后补的事    →  TDD: 先写测试再写实现
一个Main塞到底      →  分层解耦: config/document/retrieval/agent/mcp
硬编码配置散落各处  →  @ConfigurationProperties统一管理
同步阻塞等待结果    →  异步+流式: ExecutorService+SseEmitter+TokenStream
单模块思维          →  关注可扩展性: Observer解耦/MCP标准/可插拔Tool
只关注跑通          →  关注质量: 全局异常/参数校验/日志规范/评估指标");

body.Add(Sh("7.3 对课程的建议"));
body.Add(Numbered("建议增加 Agent Engineering 专项章节：当前 AI 应用开发核心已从「如何调用 API」转向「如何设计和编排 Agent」。"));
body.Add(Numbered("建议引入更多 Java 生态 AI 框架对比：除 LangChain4j 外，介绍 Spring AI、Semantic Kernel 等。"));
body.Add(Numbered("建议增加 Deploy & Ops 实践环节：容器化部署、CI/CD、监控告警等对企业级应用至关重要。"));
body.Add(Numbered("建议提供更多真实企业案例参考：若能结合实际企业知识管理需求设计作业，代入感更强。"));

// ═══ 结尾 ═══
body.Add(PageBreak());
body.Add(P("", sp:0));
body.Add(P("— 本文档完 —", center:true, sz:18, color:"999999"));

body.Append(new SectionProperties(
    new PageMargin{Top=1134,Right=1440,Bottom=1134,Left=1440,Header=720,Footer=720},
    new PageSize{Width=11906,Height=16838},
    new FooterReference{Type=HeaderFooterValues.Default, Id=footerId}
));

mainPart.Document = new Document(body);
mainPart.Document.Save();
Console.WriteLine($"OK: {outputPath}");

// ═════ 辅助函数 ═════
static Styles CreateStyles() => new Styles(
    new DocDefaults(new RunPropertiesDefault(new RunPropertiesBaseStyle(
        new RunFonts{Ascii="Calibri",HighAnsi="Calibri",EastAsia="SimSun",ComplexScript="Arial"},
        new FontSize{Val="22"}, new FontSizeComplexScript{Val="22"})),
        new ParagraphPropertiesDefault(new ParagraphPropertiesBaseStyle(
            new SpacingBetweenLines{After="160",Line="276",LineRule=LineSpacingRuleValues.Auto}))),
    StyleDef("Heading1", "Calibri Light","黑体",true,"1F4E79",36,0,new OutlineLevel{Val=0},before:360,after:240),
    StyleDef("Heading2","Calibri Light","黑体",true,"2F5496",28,1,new OutlineLevel{Val=1},before:280,after:140),
    StyleDef("Heading3","Calibri","SimSun",true,"404040",24,2,new OutlineLevel{Val=2},before:200,after:100),
    StyleDef("Normal","Calibri","SimSun",false,null,22,-1,after:160),
    StyleDef("CodeBlock","Consolas","微软雅黑",false,"24292F",18,-1,before:80,after:80,line:"240",fill:"F5F5F5",indentLeft:360)
);

static Style StyleDef(string id, string fontEast, string eastName, bool bold, string color, int sz,
    int outlineVal, OutlineLevel ol=null, int before=0, int after=0, string line=null, string fill=null, int indentL=0)
{
    var rPr = new StyleRunProperties(new RunFonts{Ascii=id=="CodeBlock"?"Consolas":"Calibri Light",HighAnsi=id=="CodeBlock"?"Consolas":"Calibri Light",EastArea=eastName});
    if(bold)rPr.Append(new Bold());
    if(color!=null)rPr.Append(new Color{Val=color});
    rPr.Append(new FontSize{Val=sz.ToString()});
    rPr.Append(new FontSizeComplexScript{Val=sz.ToString()});
    var pPr = new StyleParagraphProperties(new SpacingBetweenLines{Before=before.ToString(),After=after.ToString(),Line=line??"276",LineRule=line!=null?LineSpacingRuleValues.Exact:null});
    if(fill!=null)pPr.Append(new Shading{Val=ShadingValues.Clear,Fill=fill});
    if(indentL>0)pPr.Append(new Indentation{Left=indentL.ToString()});
    if(ol!=null)pPr.Append(ol);
    return new Style(new StyleName{Val=id},pPr,rPr){StyleId=id,Type=outlineVal==-1?StyleValues.Paragraph:StyleValues.Paragraph};
}

static Paragraph P(string text, string style="Normal", int sz=22, bool bold=false, bool center=false,
    bool italic=false, string color=null, int before=0, int after=0, int sp=0)
{
    var rp=new RunProperties();
    if(bold)rp.Append(new Bold());if(italic)rp.Append(new Italics());
    if(color!=null){rp.Append(new Color{Val=color});rp.Append(new FontSize{Val=sz.ToString()});rp.Append(new FontSizeComplexScript{Val=sz.ToString()});}
    else if(sz!=22){rp.Append(new FontSize{Val=sz.ToString()});rp.Append(new FontSizeComplexScript{Val=sz.ToString()});}
    var pp=new ParagraphProperties();
    if(style!="Normal")pp.Append(new ParagraphStyleId{Val=style});
    if(center)pp.Append(new Justification{Val=JustificationValues.Center});
    if(before>0||after>0||sp>0)pp.Append(new SpacingBetweenLines{Before=before.ToString(),After=after.ToString(),Line=sp>0?sp.ToString():null});
    return new Paragraph(pp,new Run(rp,new Text(text){Space=SpaceProcessingModeValues.Preserve}));
}

static Paragraph Ch(string t)=>new Paragraph(new ParagraphProperties(new ParagraphStyleId{Val="Heading1"}),new Run(t));
static Paragraph Sh(string t)=>new Paragraph(new ParagraphProperties(new ParagraphStyleId{Val="Heading2"}),new Run(t));
static Paragraph Sub(string t)=>new Paragraph(new ParagraphProperties(new ParagraphStyleId{Val="Heading3"}),new Run(t));
static Paragraph Bullet(string t)=>new Paragraph(new ParagraphProperties(new NumberingProperties(new NumberingLevelReference{Val=0},new NumberingId{Val=1}),new SpacingBetweenLines{After="80"}),new Run(new Text("• "+t)));
static Paragraph Numbered(string t)=>new Paragraph(new ParagraphProperties(new NumberingProperties(new NumberingLevelReference{Val=0},new NumberingId{Val=2}),new SpacingBetweenLines{After="80"}),new Run(new RunProperties(new Color{Val="333333"}),new Text(t)));
static Paragraph PageBreak()=>new Paragraph(new ParagraphProperties(new Run(){Break=new Break(){Type=BreakValues.Page}}));

static Table Table(string[] headers, string[][] data){
    var tbl=new Table();
    tbl.Append(new TableProperties(new TableWidth{Width="5000",Type=TableWidthUnitValues.Pct},
        new TableBorders(
            new TopBorder{Val=BorderValues.Single,Size=4,Color="AAAAAA"},
            new BottomBorder{Val=BorderValues.Single,Size=4,Color="AAAAAA"},
            new LeftBorder{Val=BorderValues.Single,Size=4,Color="AAAAAA"},
            new RightBorder{Val=BorderValues.Single,Size=4,Color="AAAAAA"},
            new InsideHorizontalBorder{Val=BorderValues.Single,Size=4,Color="CCCCCC"},
            new InsideVerticalBorder{Val=BorderValues.Single,Size=4,Color="CCCCCC"})));

    int totalW = 9000; var grid = new TableGrid();
    for(int i=0;i<headers.Length;i++)grid.Append(new GridColumn{Width=(totalW/headers.Length).ToString()});
    tbl.Append(grid);

    var hr = new TableRow();
    foreach(var h in headers)
        hr.Append(new TableCell(new TableCellProperties(new Shading{Val=ShadingValues.Clear,Fill="1F4E79"}),
            new Paragraph(new ParagraphProperties(new Justification{Val=JustificationValues.Center}),
                new Run(new RunProperties(new Bold(),new Color{Val="FFFFFF"},new FontSize{Val="20"}),new Text(h)))));
    tbl.Append(hr);

    foreach(var rd in data){
        var r=new TableRow();
        foreach(var ct in rd)
            r.Append(new TableCell(new TableCellProperties(new Shading{Val=ShadingValues.Clear,Fill="FFFFFF"}),
                new Paragraph(new ParagraphProperties(new SpacingBetweenLines{After="40"}),
                    new Run(new RunProperties(new FontSize{Val="20"}),new Text(ct)))));
        tbl.Append(r);
    }
    return tbl;
}

static void Add(this Body body, OpenXmlElement e){body.Append(e);}

static void Code(this Body body, string code)
{
    foreach(var line in code.Split('\n')){
        string t=line.TrimEnd('\r');
        body.Append(new Paragraph(new ParagraphProperties(new ParagraphStyleId{Val="CodeBlock"}),
            new Run(new Text(t.Length==0?" ":t))));
    }
    body.Append(new Paragraph());
}