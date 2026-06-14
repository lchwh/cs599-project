package com.rag.agent;

/**
 * RAG Agent 接口 — 由 LangChain4j AiServices 动态代理实现。
 * Phase 5 将添加 @Tool 方法供 Agent 调用。
 */
public interface RagAgent {

    String chat(String userMessage);
}
