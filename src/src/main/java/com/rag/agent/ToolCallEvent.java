package com.rag.agent;

/**
 * Agent 工具调用事件，用于 SSE 流式推送给前端展示 ReAct 过程。
 */
public record ToolCallEvent(
        String type,      // "start" | "end"
        String toolName,  // e.g. "searchKnowledgeBase"
        String input,     // tool input summary (truncated)
        String output     // tool output summary (null for "start" events)
) {}
