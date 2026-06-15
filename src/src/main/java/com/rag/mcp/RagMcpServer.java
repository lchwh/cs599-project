package com.rag.mcp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.agent.AgentTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;

@RestController
@RequestMapping("/mcp")
public class RagMcpServer {

    private static final Logger log = LoggerFactory.getLogger(RagMcpServer.class);

    private final AgentTools agentTools;
    private final ExecutorService taskExecutor;
    private final ObjectMapper objectMapper;

    public RagMcpServer(AgentTools agentTools,
                        ExecutorService taskExecutor,
                        ObjectMapper objectMapper) {
        this.agentTools = agentTools;
        this.taskExecutor = taskExecutor;
        this.objectMapper = objectMapper;
    }

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter handleMcpRequest(@RequestBody Map<String, Object> request) {
        SseEmitter emitter = new SseEmitter(60000L);
        emitter.onTimeout(() -> log.warn("MCP SSE timed out"));

        taskExecutor.execute(() -> {
            try {
                String method = (String) request.getOrDefault("method", "");
                @SuppressWarnings("unchecked")
                Map<String, Object> params = (Map<String, Object>)
                        request.getOrDefault("params", Map.of());
                Object rawId = request.getOrDefault("id", "0");

                String jsonRpc;
                if ("tools/list".equals(method)) {
                    jsonRpc = buildToolsListResponse(rawId);
                } else if ("tools/call".equals(method)) {
                    jsonRpc = buildToolCallResponse(rawId, params);
                } else if ("initialize".equals(method)) {
                    jsonRpc = buildInitializeResponse(rawId);
                } else {
                    jsonRpc = buildErrorResponse(rawId, -32601,
                            "Method not found: " + method);
                }

                log.debug("MCP response length: {}", jsonRpc.length());
                emitter.send(SseEmitter.event().data(jsonRpc));
                emitter.complete();
            } catch (Exception e) {
                log.error("MCP request error", e);
                try {
                    String errorBody = buildErrorResponse("0", -32603, e.getMessage());
                    emitter.send(SseEmitter.event().data(errorBody));
                } catch (IOException ignored) {}
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private String buildInitializeResponse(Object id) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("protocolVersion", "0.1.0");
        Map<String, Object> capabilities = new LinkedHashMap<>();
        Map<String, Object> tools = new LinkedHashMap<>();
        tools.put("listChanged", false);
        capabilities.put("tools", tools);
        result.put("capabilities", capabilities);
        Map<String, Object> serverInfo = new LinkedHashMap<>();
        serverInfo.put("name", "rag-mcp-server");
        serverInfo.put("version", "0.1.0");
        result.put("serverInfo", serverInfo);
        response.put("result", result);
        return toJson(response);
    }

    private String buildToolsListResponse(Object id) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);

        List<Map<String, Object>> tools = new ArrayList<>();

        // search_knowledge_base
        tools.add(createToolDef("search_knowledge_base",
                "搜索已上传的文档知识库", "query", "搜索关键词"));

        // calculator
        tools.add(createToolDef("calculator",
                "执行简单算术运算，支持 + - * / 和括号", "expression", "算术表达式"));

        // knowledge_stats
        tools.add(createToolDef("knowledge_stats",
                "获取知识库统计信息：文档数量、片段总数", "query", "查询参数"));

        // generate_summary
        tools.add(createToolDef("generate_summary",
                "将文本内容总结为结构化摘要", "content", "待摘要的文本内容"));

        // submit_feedback
        tools.add(createToolDef("submit_feedback",
                "记录用户对回答的反馈：正面或负面", "feedbackInfo", "反馈内容描述"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tools", tools);
        response.put("result", result);
        return toJson(response);
    }

    private Map<String, Object> createToolDef(String name, String description,
                                               String paramName, String paramDesc) {
        Map<String, Object> tool = new LinkedHashMap<>();
        tool.put("name", name);
        tool.put("description", description);

        Map<String, Object> inputSchema = new LinkedHashMap<>();
        inputSchema.put("type", "object");
        Map<String, Object> properties = new LinkedHashMap<>();
        Map<String, Object> prop = new LinkedHashMap<>();
        prop.put("type", "string");
        prop.put("description", paramDesc);
        properties.put(paramName, prop);
        inputSchema.put("properties", properties);
        inputSchema.put("required", List.of(paramName));
        tool.put("inputSchema", inputSchema);

        return tool;
    }

    private String buildToolCallResponse(Object id, Map<String, Object> params) {
        String toolName = (String) params.getOrDefault("name", "");
        @SuppressWarnings("unchecked")
        Map<String, Object> args = (Map<String, Object>)
                params.getOrDefault("arguments", Map.of());

        String resultText;
        switch (toolName) {
            case "search_knowledge_base" -> {
                String query = (String) args.getOrDefault("query", "");
                resultText = agentTools.searchKnowledgeBase(query);
            }
            case "calculator" -> {
                String expr = (String) args.getOrDefault("expression", "");
                resultText = agentTools.calculator(expr);
            }
            case "knowledge_stats" -> {
                String query = (String) args.getOrDefault("query", "");
                resultText = agentTools.knowledgeStats(query);
            }
            case "generate_summary" -> {
                String content = (String) args.getOrDefault("content", "");
                resultText = agentTools.generateSummary(content);
            }
            case "submit_feedback" -> {
                String feedback = (String) args.getOrDefault("feedbackInfo", "");
                resultText = agentTools.submitFeedback(feedback);
            }
            default ->
                resultText = null; // will trigger unknown tool error below
        }

        if (resultText == null) {
            return buildErrorResponse(id, -32602,
                    "Unknown tool: " + (toolName != null ? toolName : ""));
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> content = new LinkedHashMap<>();
        content.put("type", "text");
        content.put("text", resultText);
        result.put("content", List.of(content));
        response.put("result", result);
        return toJson(response);
    }

    private String buildErrorResponse(Object id, int code, String message) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", code);
        error.put("message", message != null ? message : "");
        response.put("error", error);
        return toJson(response);
    }

    private String toJson(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            log.error("JSON serialization error", e);
            return "{\"jsonrpc\":\"2.0\",\"error\":{\"code\":-32603,\"message\":\"Internal error\"}}";
        }
    }
}
