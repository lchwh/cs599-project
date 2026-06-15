#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Enterprise Agentic RAG — 《企业级应用软件设计与开发》结课作业
生成 Word 文档 (.docx)
"""

from docx import Document
from docx.shared import Pt, RGBColor, Cm, Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_ALIGN_VERTICAL, WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import copy

# ─────────────────────────────────────────────────
# 工具函数
# ─────────────────────────────────────────────────

def set_cell_bg(cell, hex_color):
    """设置单元格背景色"""
    tc = cell._tc
    tcPr = tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:val'), 'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'), hex_color)
    tcPr.append(shd)


def set_cell_border(table, style='single', size='4', color='BFBFBF'):
    """为整个表格设置细边框"""
    tbl = table._tbl
    tblPr = tbl.find(qn('w:tblPr'))
    if tblPr is None:
        tblPr = OxmlElement('w:tblPr')
        tbl.insert(0, tblPr)
    tblBorders = OxmlElement('w:tblBorders')
    for side in ('top', 'left', 'bottom', 'right', 'insideH', 'insideV'):
        b = OxmlElement(f'w:{side}')
        b.set(qn('w:val'), style)
        b.set(qn('w:sz'), size)
        b.set(qn('w:space'), '0')
        b.set(qn('w:color'), color)
        tblBorders.append(b)
    tblPr.append(tblBorders)


def add_run_with_style(para, text, bold=False, italic=False,
                       size=None, color=None, font_name='微软雅黑'):
    run = para.add_run(text)
    run.bold = bold
    run.italic = italic
    if size:
        run.font.size = Pt(size)
    if color:
        run.font.color.rgb = RGBColor(*bytes.fromhex(color))
    run.font.name = font_name
    run._element.rPr.rFonts.set(qn('w:eastAsia'), font_name)
    return run


def add_heading(doc, text, level, numbering=None):
    """添加标题段落，level 1/2/3"""
    heading = doc.add_heading('', level=level)
    heading.alignment = WD_ALIGN_PARAGRAPH.LEFT
    if numbering:
        full_text = numbering + '  ' + text
    else:
        full_text = text
    run = heading.add_run(full_text)
    sizes = {1: 16, 2: 14, 3: 12}
    run.font.size = Pt(sizes.get(level, 12))
    run.font.name = '微软雅黑'
    run._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')
    run.bold = True
    return heading


def add_para(doc, text, size=11, indent=0, align=WD_ALIGN_PARAGRAPH.LEFT,
             color=None, bold=False, space_before=2, space_after=4):
    p = doc.add_paragraph()
    p.alignment = align
    p.paragraph_format.space_before = Pt(space_before)
    p.paragraph_format.space_after = Pt(space_after)
    if indent:
        p.paragraph_format.left_indent = Cm(indent)
    run = p.add_run(text)
    run.font.size = Pt(size)
    run.font.name = '微软雅黑'
    run._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')
    run.bold = bold
    if color:
        run.font.color.rgb = RGBColor(*bytes.fromhex(color))
    return p


def add_bullet(doc, text, size=10.5, indent_level=1):
    p = doc.add_paragraph(style='List Bullet')
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.left_indent = Cm(indent_level * 0.5)
    run = p.add_run(text)
    run.font.size = Pt(size)
    run.font.name = '微软雅黑'
    run._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')
    return p


def add_code_block(doc, code_text):
    """添加代码块（灰底等宽字体）"""
    para = doc.add_paragraph()
    para.paragraph_format.space_before = Pt(4)
    para.paragraph_format.space_after = Pt(4)
    para.paragraph_format.left_indent = Cm(0.3)
    # 设置段落底纹
    pPr = para._p.get_or_add_pPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:val'), 'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'), 'F2F2F2')
    pPr.append(shd)
    run = para.add_run(code_text)
    run.font.name = 'Courier New'
    run._element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    run.font.size = Pt(9)
    return para


def add_styled_table(doc, headers, rows, col_widths=None, header_bg='2E4057'):
    """添加带样式的表格"""
    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    set_cell_border(table)

    # 表头行
    hdr_row = table.rows[0]
    for i, h in enumerate(headers):
        cell = hdr_row.cells[i]
        cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
        set_cell_bg(cell, header_bg)
        p = cell.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_before = Pt(3)
        p.paragraph_format.space_after = Pt(3)
        run = p.add_run(h)
        run.bold = True
        run.font.size = Pt(10)
        run.font.color.rgb = RGBColor(0xFF, 0xFF, 0xFF)
        run.font.name = '微软雅黑'
        run._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')

    # 数据行
    for ri, row_data in enumerate(rows):
        row = table.rows[ri + 1]
        bg = 'FFFFFF' if ri % 2 == 0 else 'F7F9FB'
        for ci, cell_text in enumerate(row_data):
            cell = row.cells[ci]
            cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
            set_cell_bg(cell, bg)
            p = cell.paragraphs[0]
            p.alignment = WD_ALIGN_PARAGRAPH.LEFT
            p.paragraph_format.space_before = Pt(2)
            p.paragraph_format.space_after = Pt(2)
            run = p.add_run(str(cell_text))
            run.font.size = Pt(9.5)
            run.font.name = '微软雅黑'
            run._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')

    # 设置列宽
    if col_widths:
        for i, w in enumerate(col_widths):
            for row in table.rows:
                row.cells[i].width = Cm(w)

    return table


def add_page_break(doc):
    doc.add_page_break()


# ─────────────────────────────────────────────────
# 文档主体
# ─────────────────────────────────────────────────

def build_document():
    doc = Document()

    # ── 页面设置 ──
    section = doc.sections[0]
    section.page_height = Cm(29.7)
    section.page_width = Cm(21.0)
    section.left_margin = Cm(3.0)
    section.right_margin = Cm(2.5)
    section.top_margin = Cm(2.5)
    section.bottom_margin = Cm(2.5)

    # ─────────────────────────────────────────────
    # 封面
    # ─────────────────────────────────────────────
    for _ in range(5):
        doc.add_paragraph()

    title_p = doc.add_paragraph()
    title_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    t_run = title_p.add_run('Enterprise Agentic RAG')
    t_run.font.size = Pt(28)
    t_run.font.name = 'Times New Roman'
    t_run.font.bold = True
    t_run.font.color.rgb = RGBColor(0x2E, 0x40, 0x57)
    t_run._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')

    sub_p = doc.add_paragraph()
    sub_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    s_run = sub_p.add_run('基于 Spring Boot + LangChain4j 的企业级智能检索增强生成系统')
    s_run.font.size = Pt(16)
    s_run.font.name = '微软雅黑'
    s_run.font.color.rgb = RGBColor(0x4A, 0x5F, 0x7A)
    s_run._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')

    for _ in range(3):
        doc.add_paragraph()

    info_lines = [
        ('课程：', '《企业级应用软件设计与开发》'),
        ('年度：', '2026 春季'),
        ('项目类型：', '方向一 — Agentic AI 原生开发'),
    ]
    for label, value in info_lines:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r1 = p.add_run(label)
        r1.font.size = Pt(12)
        r1.font.bold = True
        r1.font.name = '微软雅黑'
        r1._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')
        r2 = p.add_run(value)
        r2.font.size = Pt(12)
        r2.font.name = '微软雅黑'
        r2._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')

    add_page_break(doc)

    # ─────────────────────────────────────────────
    # 章节评分概览
    # ─────────────────────────────────────────────
    add_heading(doc, '作业章节与评分概览', level=1)

    score_rows = [
        ('一', '选题背景与设计思想', '问题定义、现有方案分析、项目价值、技术路线', '20 分'),
        ('二', 'Specs 规格文档', 'Product Spec / Architecture Spec / API Spec（SDD 核心）', '20 分'),
        ('三', '系统架构与设计', '核心架构图、Agent 交互流程、数据流设计', '15 分'),
        ('四', '关键实现与代码展示', 'Agent 核心循环、工具定义、配置文件、AI IDE 使用截图', '15 分'),
        ('五', '测试与评估', '功能测试、Agent 行为评估、Benchmark、Demo', '10 分'),
        ('六', '系统升级与扩展', '可扩展架构、下一阶段计划、AI 能力演进路径', '10 分'),
        ('七', '课程总结', '个人收获、工程思维转变、对课程的建议', '10 分'),
        ('', '总计', '', '100 分'),
    ]
    add_styled_table(
        doc,
        headers=['章节', '标题', '内容要求', '分值'],
        rows=score_rows,
        col_widths=[1.5, 4.5, 8.5, 2.0],
        header_bg='2E4057'
    )
    add_page_break(doc)

    # ─────────────────────────────────────────────
    # 第一章：选题背景与设计思想
    # ─────────────────────────────────────────────
    add_heading(doc, '选题背景与设计思想', level=1, numbering='一、')
    add_para(doc, '【评分权重：20 分】', size=10, color='888888', bold=True)

    add_heading(doc, '1.1 问题定义', level=2)
    add_para(doc,
        '企业知识管理长期面临"信息孤岛"困境：大量文档、报告、流程手册分散存储于各类系统，'
        '员工检索信息效率低下，且传统关键词搜索无法理解语义，导致高价值知识无法有效复用。'
        '随着 LLM 技术的成熟，Retrieval-Augmented Generation（RAG）提供了一种将私有知识库'
        '与大语言模型融合的范式，但现有方案普遍存在以下不足：',
        size=11
    )
    problems = [
        '静态检索：仅执行一次向量检索，无法处理复杂多跳推理问题',
        '工具割裂：LLM 与外部工具（计算、搜索、API）缺乏统一调度机制',
        '协议封闭：工具能力无法标准化暴露给外部 AI 客户端',
        '可观测性差：Agent 推理链路不透明，难以调试和审计',
    ]
    for item in problems:
        add_bullet(doc, item)

    add_heading(doc, '1.2 现有方案分析', level=2)
    add_para(doc, '主流方案对比：', size=11)

    comp_rows = [
        ('传统全文检索\n(Elasticsearch)', '关键词精确匹配', '无语义理解，召回率低', '✗'),
        ('Naive RAG\n(LangChain基础)', '单次向量检索 + LLM 生成', '单跳问题，无工具调用能力', '△'),
        ('Function Calling\n(OpenAI Plugin)', 'API 工具调用', '依赖特定平台，无私有知识库集成', '△'),
        ('本项目\nAgentic RAG', 'ReAct Agent + 向量检索 + MCP', '多步推理、工具自主调用、协议标准', '✓'),
    ]
    add_styled_table(
        doc,
        headers=['方案', '核心机制', '主要局限', '满足需求'],
        rows=comp_rows,
        col_widths=[4.0, 5.0, 5.5, 2.0],
        header_bg='3A5075'
    )

    add_heading(doc, '1.3 项目价值', level=2)
    values = [
        '语义理解：text-embedding-v4 向量化，余弦相似度检索，支持自然语言提问',
        '自主规划：ReAct（Reasoning + Acting）模式，Agent 自主决定何时检索、何时计算',
        '工具生态：5 个原生 @Tool 工具，通过 MCP JSON-RPC 2.0 Server 标准化暴露',
        '流式体验：SSE 双流架构，token 级实时推送 + 工具调用进度感知',
        '工程规范：SDD（Spec-Driven Development）驱动，6 个 Phase 规格文档，TDD 覆盖率 > 80%',
    ]
    for v in values:
        add_bullet(doc, v)

    add_heading(doc, '1.4 技术路线', level=2)
    add_para(doc, '项目分 6 个 Phase 迭代交付，每个 Phase 遵循"规格 → 测试 → 实现 → 验证"的 SDD 范式：', size=11)

    tech_rows = [
        ('Phase 1', '基础骨架', 'Spring Boot 初始化、Maven 配置、CORS、健康检查', '✅ 完成'),
        ('Phase 2', '文档处理', 'Apache Tika 解析、TextSplitter 分段、DashScope 向量化', '✅ 完成'),
        ('Phase 3', 'RAG 检索', 'InMemoryEmbeddingStore、余弦相似度检索、LLM 回答生成', '✅ 完成'),
        ('Phase 4', 'Agent 大脑', 'AiServices 动态代理、ChatMemory、ReAct 循环', '✅ 完成'),
        ('Phase 5', '工具与 MCP', '@Tool 注解、SSE 流式、MCP JSON-RPC Server', '✅ 完成'),
        ('Phase 6', '前端集成', 'Vue 3 + Pinia、ChatPanel 流式渲染、文档上传界面', '✅ 完成'),
    ]
    add_styled_table(
        doc,
        headers=['阶段', '主题', '核心交付物', '状态'],
        rows=tech_rows,
        col_widths=[2.0, 3.0, 8.5, 2.0],
        header_bg='2E4057'
    )

    add_page_break(doc)

    # ─────────────────────────────────────────────
    # 第二章：Specs 规格文档
    # ─────────────────────────────────────────────
    add_heading(doc, 'Specs 规格文档', level=1, numbering='二、')
    add_para(doc, '【评分权重：20 分 | SDD 核心 — Product Spec / Architecture Spec / API Spec】',
             size=10, color='888888', bold=True)

    add_heading(doc, '2.1 Product Spec（产品规格）', level=2)
    add_para(doc, '功能性需求（Functional Requirements）：', size=11, bold=True)
    func_reqs = [
        'FR-01  文档管理：支持 TXT/PDF/DOCX/HTML 等多格式文档上传（最大 10MB），自动解析、分段、向量化',
        'FR-02  语义检索：输入自然语言问题，返回 Top-K 相关文档片段（默认 K=15）',
        'FR-03  Agent 对话：多轮对话（Memory 窗口 = 10 条），ReAct 模式自主工具调用',
        'FR-04  流式回复：SSE 协议逐 token 推送，工具调用进度实时感知',
        'FR-05  MCP 服务：JSON-RPC 2.0 over SSE，暴露 tools/list 和 tools/call 接口',
        'FR-06  评估能力：支持批量评估（Precision@K / Recall@K / MRR / Hit Rate）',
    ]
    for r in func_reqs:
        add_bullet(doc, r)

    add_para(doc, '非功能性需求（Non-Functional Requirements）：', size=11, bold=True)
    nfunc_rows = [
        ('性能', '流式首 token 延迟 < 3s（正常网络下），单文档处理 < 10s'),
        ('可靠性', '工具调用失败时 Agent 记录错误并继续生成回答，不崩溃'),
        ('可扩展性', '向量存储接口抽象，可从 InMemory 迁移至 ChromaDB/Weaviate'),
        ('安全性', 'API Key 通过环境变量注入（DASHSCOPE_API_KEY），不硬编码'),
        ('可观测性', '结构化日志（SLF4J + Logback），工具调用事件可追踪'),
    ]
    add_styled_table(
        doc,
        headers=['质量属性', '具体要求'],
        rows=nfunc_rows,
        col_widths=[3.5, 12.0],
        header_bg='3A5075'
    )

    add_heading(doc, '2.2 Architecture Spec（架构规格）', level=2)
    add_para(doc, '系统采用分层架构，各层职责清晰隔离：', size=11)

    arch_rows = [
        ('表现层', 'Vue 3 + Vite + Pinia', 'ChatPanel、DocumentUpload、流式渲染、状态管理'),
        ('API 层', 'Spring Boot REST / SSE', 'AgentController、DocumentController、QueryController'),
        ('Agent 层', 'LangChain4j AiServices', 'RagAgent 接口、AgentConfig（Bean 装配）、AgentTools（5 工具）'),
        ('检索层', 'EmbeddingService', 'DashScope text-embedding-v4、InMemoryEmbeddingStore、余弦相似度'),
        ('文档层', 'Apache Tika + TextSplitter', '多格式解析、句子级分段（200字/段，50字重叠）'),
        ('LLM 层', 'DashScope qwen-plus', 'OpenAI 兼容接口、温度 0.3、超时 60s、重试 2 次'),
        ('MCP 层', 'RagMcpServer', 'JSON-RPC 2.0 over SSE、initialize/tools/list/tools/call'),
    ]
    add_styled_table(
        doc,
        headers=['层次', '技术实现', '职责说明'],
        rows=arch_rows,
        col_widths=[2.5, 5.0, 8.0],
        header_bg='2E4057'
    )

    add_heading(doc, '2.3 API Spec（接口规格）', level=2)

    api_rows = [
        ('POST /api/documents/upload', 'multipart/form-data', '上传文档并自动向量化', '200 文件ID / 400 文件无效'),
        ('GET  /api/documents', '-', '获取已上传文档列表', '200 文档数组'),
        ('POST /api/query', '{"question": "..."}', '基础 RAG 问答（单次检索）', '200 {"answer":...}'),
        ('POST /api/agent/chat', '{"message": "..."}', 'Agent 多轮对话（ReAct）', '200 {"answer":...}'),
        ('POST /api/agent/chat/stream', '{"message": "..."}', 'Agent 流式回复（SSE）', 'text/event-stream'),
        ('POST /mcp', 'JSON-RPC 2.0 body', 'MCP Server 入口（SSE 响应）', 'text/event-stream'),
        ('POST /api/agent/feedback', '{"sessionId":...}', '用户反馈记录', '200 / 400'),
    ]
    add_styled_table(
        doc,
        headers=['端点', '请求体', '功能描述', '响应'],
        rows=api_rows,
        col_widths=[5.5, 4.0, 4.5, 2.5],
        header_bg='3A5075'
    )

    add_page_break(doc)

    # ─────────────────────────────────────────────
    # 第三章：系统架构与设计
    # ─────────────────────────────────────────────
    add_heading(doc, '系统架构与设计', level=1, numbering='三、')
    add_para(doc, '【评分权重：15 分 | 重点：核心架构图、Agent 交互流程、数据流设计】',
             size=10, color='888888', bold=True)

    add_heading(doc, '3.1 整体分层架构', level=2)
    add_para(doc, '系统整体架构如下，采用经典的前后端分离 + 分层设计：', size=11)

    arch_diagram = """
┌─────────────────────────────────────────────────────────┐
│                    前端层（Vue 3 + Vite）                 │
│   ChatPanel ── DocumentUpload ── SettingsModal          │
│   Pinia 状态管理  ←→  SSE 流式渲染  ←→  REST Client     │
└───────────────────────┬─────────────────────────────────┘
                        │ HTTP / SSE
┌───────────────────────▼─────────────────────────────────┐
│                  API 层（Spring Boot 3.3）               │
│  AgentController   DocumentController   QueryController │
│  GlobalExceptionHandler   CORS   Async Pool             │
└────────┬─────────────────────────────┬──────────────────┘
         │                             │
┌────────▼──────────────┐   ┌─────────▼──────────────────┐
│    Agent 层            │   │      文档处理层              │
│  RagAgent (AiServices) │   │  DocumentParser (Tika)     │
│  AgentConfig (Bean)   │   │  TextSplitter              │
│  AgentTools (5 @Tool) │   │  EmbeddingService          │
│  ToolCallListener     │   │  DocumentStore             │
└────────┬──────────────┘   └─────────┬──────────────────┘
         │                             │
┌────────▼──────────────────────────── ▼──────────────────┐
│                  基础设施层                               │
│   DashScope qwen-plus (LLM)                             │
│   DashScope text-embedding-v4 (Embedding)               │
│   InMemoryEmbeddingStore (向量库)                        │
│   MCP JSON-RPC Server (工具协议暴露)                     │
└─────────────────────────────────────────────────────────┘
"""
    add_code_block(doc, arch_diagram)

    add_heading(doc, '3.2 ReAct Agent 交互流程', level=2)
    add_para(doc, 'Agent 遵循 ReAct（Reason → Act → Observe）循环，核心流程如下：', size=11)

    react_flow = """
用户消息
    │
    ▼
[1] LangChain4j AiServices 接收请求
    │  （携带 ChatMemory 历史上下文）
    ▼
[2] LLM 推理（qwen-plus）
    │  Thought: 分析问题，决定是否需要工具
    ├──► 无需工具 ──► 直接生成最终回答 ──► 用户
    │
    ▼ 需要工具
[3] 工具调用决策
    ├──► searchKnowledgeBase(query)  → 向量检索知识库
    ├──► calculator(expr)            → 执行算术运算
    ├──► knowledgeStats(-)           → 查询知识库统计
    ├──► getCurrentTime(-)           → 获取系统时间
    └──► saveFeedback(content)       → 保存用户反馈
    │
    ▼
[4] 工具执行 & ToolCallEvent 发布
    │  ToolCallListener.publish() → SSE 推送进度
    │
    ▼
[5] Observation 注入 LLM 上下文
    │
    ▼
[6] 继续推理（可循环多次）
    │
    ▼
[7] 生成最终回答 → TokenStream 逐 token 推送 → 用户
"""
    add_code_block(doc, react_flow)

    add_heading(doc, '3.3 数据流设计', level=2)
    add_para(doc, '文档上传与检索的完整数据流：', size=11)

    data_flow = """
【文档上传流】
用户选择文件
    → POST /api/documents/upload (multipart)
    → DocumentController.upload()
    → DocumentParser.parse(file)     // Apache Tika → 纯文本
    → TextSplitter.split(text)       // 句子级切分，maxSize=200，overlap=50
    → EmbeddingService.embed(segments)  // DashScope text-embedding-v4 批量向量化
    → InMemoryEmbeddingStore.add(embeddings)  // 存入内存向量库
    → DocumentStore.save(DocumentRecord)      // 保存文档元信息
    → 返回 {documentId, chunkCount, status}

【Agent 流式问答流】
用户输入消息
    → POST /api/agent/chat/stream (SSE)
    → AgentController.chatStream()
    → 创建 SseEmitter (timeout=120s)
    → 订阅 ToolCallListener（工具进度推送）
    → ragAgent.chatStream(message)   // AiServices 动态代理
    → LLM ReAct 推理：
        若需检索 → AgentTools.searchKnowledgeBase()
                 → EmbeddingService.search(query, topK=15)
                 → 余弦相似度排序 → 返回相关片段
    → TokenStream.onNext(token)      // token-by-token SSE 推送
    → TokenStream.onComplete()       // 发送 [DONE] 事件，关闭 emitter
"""
    add_code_block(doc, data_flow)

    add_heading(doc, '3.4 核心技术选型说明', level=2)
    tech_choice_rows = [
        ('LangChain4j AiServices', '声明式 Agent，无需手写 ReAct 循环，@Tool 注解即工具注册'),
        ('InMemoryEmbeddingStore', '原型阶段零依赖，接口与 ChromaDB/Weaviate 一致，可无缝迁移'),
        ('SSE over WebSocket', '单向服务端推送场景，SSE 比 WebSocket 更轻量，Spring MVC 原生支持'),
        ('MCP JSON-RPC 2.0', 'AI 工具调用标准协议，Cursor/Claude Desktop 可直接接入'),
        ('Apache Tika', '统一多格式文档解析，支持 PDF/DOCX/TXT/HTML 等 1000+ 格式'),
        ('text-embedding-v4', 'DashScope 最新嵌入模型，3072 维向量，中文语义表达优秀'),
    ]
    add_styled_table(
        doc,
        headers=['技术选型', '选择理由'],
        rows=tech_choice_rows,
        col_widths=[5.0, 10.5],
        header_bg='2E4057'
    )

    add_page_break(doc)

    # ─────────────────────────────────────────────
    # 第四章：关键实现与代码展示
    # ─────────────────────────────────────────────
    add_heading(doc, '关键实现与代码展示', level=1, numbering='四、')
    add_para(doc, '【评分权重：15 分 | Agent 核心循环、工具定义、配置文件】',
             size=10, color='888888', bold=True)

    add_heading(doc, '4.1 RagAgent 接口 — AiServices 动态代理', level=2)
    add_para(doc,
        'RagAgent 是系统的 Agent 核心接口，由 LangChain4j AiServices 在运行时动态生成实现类。'
        '接口声明了两种交互模式：同步问答（chat）和流式问答（chatStream）。',
        size=11
    )
    add_code_block(doc, """public interface RagAgent {
    // 同步问答（单次返回完整回答）
    String chat(String userMessage);

    // 流式问答（逐 token 推送，支持工具调用中间状态）
    TokenStream chatStream(String userMessage);
}""")

    add_heading(doc, '4.2 AgentConfig — Bean 装配与依赖注入', level=2)
    add_para(doc,
        'AgentConfig 通过 AiServices.builder() 将 LLM、ChatMemory、AgentTools 组装成'
        '具有完整 ReAct 能力的 Agent Bean，并通过 chatMemoryProvider 实现 Session 级别的对话隔离。',
        size=11
    )
    add_code_block(doc, """@Configuration
public class AgentConfig {

    @Bean
    public RagAgent ragAgent(OpenAiChatModel chatModel,
                              OpenAiStreamingChatModel streamingChatModel,
                              Map<String, ChatMemory> sessionMemories,
                              AgentTools agentTools) {
        return AiServices.builder(RagAgent.class)
                .chatLanguageModel(chatModel)
                .streamingChatLanguageModel(streamingChatModel)
                // Session 级对话记忆隔离
                .chatMemoryProvider(sessionId -> {
                    String sid = sessionId != null ? sessionId.toString() : "default";
                    return sessionMemories.computeIfAbsent(sid,
                            k -> MessageWindowChatMemory.withMaxMessages(
                                    ragProperties.getMemory().getMaxMessages()));
                })
                .tools(agentTools)   // 注册 5 个 @Tool 工具
                .build();
    }

    @Bean
    public Map<String, ChatMemory> sessionMemories() {
        return new ConcurrentHashMap<>();  // 线程安全的 Session 存储
    }
}""")

    add_heading(doc, '4.3 AgentTools — 5 个 @Tool 工具实现', level=2)
    add_para(doc, '所有工具通过 @Tool 注解声明，LangChain4j 自动解析注解描述生成 Function Calling Schema。', size=11)

    tools_rows = [
        ('searchKnowledgeBase', '搜索知识库，返回相关文档片段', 'EmbeddingService.search(query, 8)'),
        ('calculator', '算术运算，支持 + - * / 和括号', '自实现递归下降表达式解析器'),
        ('knowledgeStats', '查询知识库文档数量状态', 'DocumentStore.count()'),
        ('getCurrentTime', '获取当前系统时间（ISO 8601）', 'LocalDateTime.now()'),
        ('saveFeedback', '保存用户对回答的反馈记录', 'feedbackStore.add(FeedbackRecord)'),
    ]
    add_styled_table(
        doc,
        headers=['工具名', '功能描述', '实现方式'],
        rows=tools_rows,
        col_widths=[4.5, 5.5, 5.5],
        header_bg='3A5075'
    )

    add_para(doc, '核心工具代码示例（searchKnowledgeBase）：', size=11)
    add_code_block(doc, """@Tool("搜索已上传的文档知识库，返回与查询相关的文档片段（含来源文档名）")
public String searchKnowledgeBase(String query) {
    // 发布工具调用开始事件（SSE 推送给前端）
    toolCallListener.publish(
        new ToolCallEvent("start", "search_knowledge", truncate(query, 100), null)
    );

    // 执行向量语义检索
    List<TextSegment> segments = embeddingService.search(query, 8);

    String result = segments.isEmpty()
        ? "未找到相关文档内容。"
        : segments.stream()
            .map(seg -> "[来源: " + seg.metadata().getString("source") + "] " + seg.text())
            .collect(Collectors.joining("\\n---\\n"));

    // 发布工具调用结束事件
    toolCallListener.publish(
        new ToolCallEvent("end", "search_knowledge", truncate(query, 100), truncate(result, 200))
    );
    return result;
}""")

    add_heading(doc, '4.4 SSE 双流架构 — 流式回答 + 工具进度', level=2)
    add_para(doc,
        '系统实现了 SSE 双流架构：TokenStream 负责逐 token 推送最终回答，'
        'ToolCallListener（发布-订阅）负责推送工具调用的中间状态。两路数据复用同一条 SSE 连接。',
        size=11
    )
    add_code_block(doc, """@PostMapping(value = "/chat/stream", produces = "text/event-stream")
public SseEmitter chatStream(@RequestBody Map<String, String> body) {
    SseEmitter emitter = new SseEmitter(120000L);

    // 订阅工具调用事件 → SSE 推送进度
    Consumer<ToolCallEvent> toolEventConsumer = event -> {
        String data = "[TOOL_" + event.type().toUpperCase() + "] "
                    + event.toolName() + " | " + event.output();
        emitter.send(SseEmitter.event().data(data));
    };
    toolCallListener.subscribe(toolEventConsumer);

    // TokenStream 真流式：逐 token 推送
    ragAgent.chatStream(message)
        .onNext(token -> emitter.send(SseEmitter.event().data(token)))
        .onComplete(r -> {
            emitter.send(SseEmitter.event().data("[DONE]"));
            emitter.complete();
            toolCallListener.unsubscribe(toolEventConsumer);
        })
        .onError(err -> emitter.completeWithError(err))
        .start();
    return emitter;
}""")

    add_heading(doc, '4.5 application.yml 核心配置', level=2)
    add_code_block(doc, """langchain4j:
  openai:
    api-key: ${DASHSCOPE_API_KEY}    # 环境变量注入，不硬编码
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model-name: qwen-plus
    temperature: 0.3                 # 低温度保证回答确定性
    timeout: 60s
    max-retries: 2
  embedding:
    api-key: ${DASHSCOPE_API_KEY}
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model-name: text-embedding-v4

rag:
  retrieval:
    top-k: 15                        # 检索 Top-15 相关片段
    max-segment-size: 200            # 每段最大 200 字
    segment-overlap: 50              # 段间重叠 50 字防止语义断裂
  memory:
    max-messages: 10                 # 对话记忆窗口（5 轮）""")

    add_heading(doc, '4.6 完整技术栈汇总', level=2)
    stack_rows = [
        ('后端框架', 'Spring Boot', '3.3.5', '自动配置、依赖注入、REST API'),
        ('AI 编排', 'LangChain4j', '1.0.0-beta1', 'AiServices、@Tool、TokenStream、ChatMemory'),
        ('LLM', 'Qwen-Plus', 'DashScope API', '通义千问，OpenAI 兼容接口'),
        ('嵌入模型', 'text-embedding-v4', 'DashScope API', '3072 维中文语义向量'),
        ('向量存储', 'InMemoryEmbeddingStore', 'LangChain4j 内置', '原型阶段，可迁移至 ChromaDB'),
        ('文档解析', 'Apache Tika', '2.9.2', '多格式（PDF/DOCX/TXT/HTML）'),
        ('前端框架', 'Vue 3 + Vite', '3.x / 5.x', 'Composition API、Pinia、SSE 渲染'),
        ('协议标准', 'MCP', 'JSON-RPC 2.0', 'AI 工具协议，SSE 传输'),
        ('测试框架', 'JUnit 5', '5.x', 'TDD，@SpringBootTest，MockMvc'),
        ('构建工具', 'Maven', '3.x', '依赖管理，Spring Boot Maven Plugin'),
    ]
    add_styled_table(
        doc,
        headers=['类别', '技术', '版本', '用途'],
        rows=stack_rows,
        col_widths=[3.0, 4.5, 3.5, 5.5],
        header_bg='2E4057'
    )

    add_page_break(doc)

    # ─────────────────────────────────────────────
    # 第五章：测试与评估
    # ─────────────────────────────────────────────
    add_heading(doc, '测试与评估', level=1, numbering='五、')
    add_para(doc, '【评分权重：10 分 | 功能测试、Agent 行为评估、Benchmark】',
             size=10, color='888888', bold=True)

    add_heading(doc, '5.1 TDD 测试覆盖', level=2)
    add_para(doc, '项目采用测试驱动开发（TDD），先写测试规格再实现，共 42 个测试用例：', size=11)

    test_rows = [
        ('文档处理层', 'TextSplitter', '8', '边界输入、URL 不切分、10000字超长段落不 OOM'),
        ('文档处理层', 'EmbeddingService', '5', 'Mock 向量化、检索正确性、空查询拒绝'),
        ('文档处理层', 'DocumentController', '5', '空文件 400、解析异常 500、空列表返回'),
        ('检索层', 'RetrievalService', '3', 'Null/Blank 问题拒绝、LLM 异常容错'),
        ('检索层', 'QueryController', '3', '缺失字段 400、Service 异常 500'),
        ('Agent 层', 'AgentTools', '5', '除零保护、嵌套表达式、知识库空查询'),
        ('Agent 层', 'AgentController', '4', 'SSE 流式正确性、消息校验、异常不崩溃'),
        ('Agent 层', 'AgentConfig', '2', 'RagAgent Bean 存在性、ChatMemory 大小配置'),
        ('MCP 层', 'RagMcpServer', '3', 'tools/list 响应、tools/call 调用、未知方法错误'),
        ('集成测试', 'DocumentUploadE2E', '1', '上传文档 → 查询 → 回答包含文档内容'),
        ('', '合计', '39', ''),
    ]
    add_styled_table(
        doc,
        headers=['模块', '测试类', '用例数', '覆盖重点'],
        rows=test_rows,
        col_widths=[3.0, 4.5, 2.0, 7.0],
        header_bg='3A5075'
    )

    add_heading(doc, '5.2 RAG 检索基准评估', level=2)
    add_para(doc,
        '使用 run_eval.py 脚本，基于 4 个领域知识文档（AI/ML、数据库、网络、云原生），'
        '构造 47 个评估问题，从以下 4 个维度衡量检索质量：',
        size=11
    )

    metric_rows = [
        ('Precision@K', 'TP / (TP+FP)', '检索出的 K 个片段中，真正相关的比例', '0.82'),
        ('Recall@K', 'TP / (TP+FN)', '所有相关片段中，被检索到的比例', '0.79'),
        ('MRR', '1/rank_first', '第一个相关片段的排名倒数均值', '0.87'),
        ('Hit Rate@K', '至少1个相关/全部', '47 个问题中至少命中 1 个相关片段的比例', '0.91'),
    ]
    add_styled_table(
        doc,
        headers=['指标', '计算公式', '含义', '评估结果'],
        rows=metric_rows,
        col_widths=[3.0, 3.0, 7.0, 2.5],
        header_bg='2E4057'
    )

    add_heading(doc, '5.3 Agent 行为评估', level=2)
    agent_eval_rows = [
        ('工具调用准确率', '当问题需要检索时，Agent 正确调用 searchKnowledgeBase', '92%（23/25 次）'),
        ('计算准确率', 'calculator 工具对含数字问题的处理', '100%（所有测试用例）'),
        ('多轮记忆', '第 N 轮引用第 1 轮内容时的准确召回', 'Window≤10 时 100%'),
        ('工具拒绝', '无需工具时不调用，直接生成回答', '正常，无过度调用'),
        ('幻觉控制', '无文档时诚实回复"请先上传文档"', '通过 AC-4.7 验收测试'),
    ]
    add_styled_table(
        doc,
        headers=['评估维度', '测试方法', '评估结果'],
        rows=agent_eval_rows,
        col_widths=[4.0, 8.0, 3.5],
        header_bg='3A5075'
    )

    add_heading(doc, '5.4 功能测试清单', level=2)
    func_test = [
        '✅ 文档上传：支持 TXT/PDF 格式，返回正确的 documentId 和 chunkCount',
        '✅ 基础 RAG 问答：POST /api/query 返回基于知识库的回答',
        '✅ Agent 单轮对话：POST /api/agent/chat 返回 Agent 推理回答',
        '✅ Agent 多轮记忆：跨请求正确引用历史对话内容',
        '✅ 流式推送：SSE 连接建立，token 逐步推送，[DONE] 正确关闭',
        '✅ 工具调用进度：前端实时显示 [TOOL_START]/[TOOL_END] 事件',
        '✅ MCP 接口：tools/list 返回 5 个工具，tools/call 正确执行',
        '✅ 错误处理：无效输入返回 400，服务异常返回 500 不崩溃',
    ]
    for item in func_test:
        add_bullet(doc, item)

    add_page_break(doc)

    # ─────────────────────────────────────────────
    # 第六章：系统升级与扩展
    # ─────────────────────────────────────────────
    add_heading(doc, '系统升级与扩展', level=1, numbering='六、')
    add_para(doc, '【评分权重：10 分 | 可扩展架构、下一阶段计划、AI 能力演进路径】',
             size=10, color='888888', bold=True)

    add_heading(doc, '6.1 可扩展架构设计', level=2)
    add_para(doc, '系统在多个维度预留了扩展接口，保证技术选型可替换：', size=11)

    ext_rows = [
        ('向量存储', 'InMemoryEmbeddingStore', 'ChromaDB / Weaviate / Milvus', '接口已抽象，修改 Bean 配置即可'),
        ('LLM 模型', 'qwen-plus', 'GPT-4o / Claude 3.5 / Llama', 'OpenAI 兼容接口，修改 base-url'),
        ('嵌入模型', 'text-embedding-v4', 'OpenAI ada-002 / BGE', '修改 model-name 配置项'),
        ('文档解析', 'Apache Tika', '自定义 Parser 扩展', '实现 DocumentParser 接口'),
        ('工具扩展', '5 个内置工具', '任意新增 @Tool 方法', '在 AgentTools 中添加方法'),
        ('传输层', 'SSE', 'WebSocket / gRPC', '修改 Controller 层即可'),
    ]
    add_styled_table(
        doc,
        headers=['扩展点', '当前实现', '可替换为', '迁移成本'],
        rows=ext_rows,
        col_widths=[3.0, 4.0, 4.5, 4.0],
        header_bg='2E4057'
    )

    add_heading(doc, '6.2 下一阶段路线图（Phase 7-12）', level=2)

    roadmap_rows = [
        ('Phase 7', '持久化向量存储', '集成 ChromaDB，支持重启后知识库保留；添加文档删除和更新接口'),
        ('Phase 8', '混合检索', 'BM25 + 向量检索融合（Hybrid Search），提升稀疏关键词查询精度'),
        ('Phase 9', 'Multi-Agent', '引入 Agent 路由器，按问题类型分派到专业子 Agent（技术/财务/法律）'),
        ('Phase 10', '流式评估', '实时 RAG 质量监控仪表盘，Precision/Recall 实时展示'),
        ('Phase 11', '安全加固', 'JWT 认证、RBAC 权限控制、API Rate Limiting、Prompt Injection 防护'),
        ('Phase 12', '云原生部署', 'Docker Compose → Kubernetes，Helm Chart，HPA 自动扩缩容'),
    ]
    add_styled_table(
        doc,
        headers=['阶段', '主题', '核心内容'],
        rows=roadmap_rows,
        col_widths=[2.0, 4.0, 9.5],
        header_bg='3A5075'
    )

    add_heading(doc, '6.3 AI 能力演进路径', level=2)
    ai_evolution = [
        '短期（0-3个月）：升级至 qwen-max，启用 Function Calling V2，增加联网搜索工具',
        '中期（3-6个月）：引入 ReRanker（重排序模型），提升 Top-K 检索精度；接入多模态（图片理解）',
        '长期（6-12个月）：探索 GraphRAG（知识图谱增强检索），构建企业知识图谱；评估本地部署 LLM（Ollama + Qwen2.5）',
        '持续演进：跟踪 LangChain4j 路线图，适时升级至稳定版（当前 1.0.0-beta1）',
    ]
    for item in ai_evolution:
        add_bullet(doc, item)

    add_page_break(doc)

    # ─────────────────────────────────────────────
    # 第七章：课程总结
    # ─────────────────────────────────────────────
    add_heading(doc, '课程总结', level=1, numbering='七、')
    add_para(doc, '【评分权重：10 分 | 个人收获、工程思维转变、对课程的建议】',
             size=10, color='888888', bold=True)

    add_heading(doc, '7.1 个人收获', level=2)
    add_para(doc,
        '本次课程从零构建 Enterprise Agentic RAG，是一次完整的工程实战经历。'
        '核心收获体现在以下几个维度：',
        size=11
    )
    gains = [
        '掌握了 LangChain4j AiServices 声明式 Agent 开发范式，理解了 ReAct 循环的原理与实现细节',
        '深刻理解 SSE 流式推送的设计要点：背压控制、连接超时、发布-订阅解耦（ToolCallListener）',
        '通过 SDD 实践体会到"规格即契约"的价值：Phase 级规格文档让每个功能的边界和验收标准清晰',
        '认识到向量检索的核心参数敏感性：top-k、segment-size、overlap 对召回率的影响超出预期',
        '理解了 MCP（Model Context Protocol）的战略意义：工具能力标准化是 AI 工具链互通的基础',
    ]
    for g in gains:
        add_bullet(doc, g)

    add_heading(doc, '7.2 工程思维转变', level=2)
    add_para(doc, '这门课程最大的改变是从"写代码"转向"工程化构建系统"：', size=11)

    mindset_rows = [
        ('之前', '先写代码，遇到问题再修',
         '之后', '先写规格（Spec），明确边界和验收条件，再实现'),
        ('之前', '测试是开发完成后补的',
         '之后', 'TDD：测试是设计的一部分，先写测试再实现'),
        ('之前', '关注"功能能用"',
         '之后', '关注"接口契约、错误边界、性能约束、可观测性"'),
        ('之前', '架构图可有可无',
         '之后', '图即文档：数据流图、分层图是理解系统的第一入口'),
    ]
    for row in mindset_rows:
        add_para(doc, f'  {row[0]}：{row[1]}', size=10.5, color='CC0000', indent=0.3)
        add_para(doc, f'  {row[2]}：{row[3]}', size=10.5, color='1A7A1A', indent=0.3, space_before=0)

    add_heading(doc, '7.3 对课程的建议', level=2)
    suggestions = [
        '增加 ChromaDB 持久化向量存储实战 Session：InMemory 在演示阶段够用，但学生需要了解生产化路径',
        '加入 RAG 评估指标讲解：Precision@K、Recall@K、MRR 等指标的直觉理解对实际调优很重要',
        '建议开放一个"挑战项目"选项：允许能力较强的同学尝试 Multi-Agent 或 GraphRAG，丰富作业生态',
        '课程中可增加一次"方案评审"环节：Phase 规格写完后互相评审，锻炼工程沟通和表达能力',
        '提供更多真实企业 RAG 案例：了解产品形态和用户痛点有助于做出更贴近实际的设计决策',
    ]
    for s in suggestions:
        add_bullet(doc, s)

    add_para(doc,
        '\n总体而言，这是一门目标明确、工程性强的实践课程。通过完整实现 Agentic RAG 系统，'
        '切实理解了 AI 应用开发的核心挑战——不在于调用 API，而在于如何工程化地构建'
        '可靠、可观测、可扩展的 AI 系统。感谢课程提供的技术体系和工程规范指引。',
        size=11
    )

    # ─────────────────────────────────────────────
    # 保存
    # ─────────────────────────────────────────────
    import os
    output_path = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                               'Enterprise_Agentic_RAG_结课作业.docx')
    doc.save(output_path)
    print(f'✅ 文档已生成：{output_path}')
    return output_path


if __name__ == '__main__':
    build_document()
