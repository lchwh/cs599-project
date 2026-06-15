package com.rag.agent;

import dev.langchain4j.service.TokenStream;

/**
 * RAG Agent 接口 — 由 LangChain4j AiServices 动态代理实现。
 *
 * <p>Agent 具备以下能力：
 * <ul>
 *   <li>对话记忆：通过 {@link dev.langchain4j.memory.ChatMemory} 维护多轮对话上下文</li>
 *   <li>工具调用：通过 {@link AgentTools} 中的 {@link dev.langchain4j.agent.tool.Tool @Tool} 方法</li>
 *   <li>RAG 检索：通过 {@code searchKnowledgeBase} 工具搜索已上传文档</li>
 *   <li>流式输出：通过 TokenStream 实现真正的 token-by-token 流式回复</li>
 * </ul>
 *
 * <p>AiServices 在运行时生成实现类，根据用户消息自动决定是否调用工具。
 */
public interface RagAgent {

    /**
     * 向 Agent 发送用户消息并获取回复（非流式）。
     *
     * @param userMessage 用户输入，不能为 null 或空字符串
     * @return Agent 的回复文本
     */
    String chat(String userMessage);

    /**
     * 向 Agent 发送用户消息并获取流式回复（TokenStream）。
     * 支持工具调用的 ReAct 循环——工具执行期间流暂停，完成后恢复。
     *
     * @param userMessage 用户输入
     * @return TokenStream，可用于逐 token 消费
     */
    TokenStream chatStream(String userMessage);
}
