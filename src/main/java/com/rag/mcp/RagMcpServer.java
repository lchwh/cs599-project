package com.rag.mcp;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.segment.TextSegment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/mcp")
public class RagMcpServer {

    private static final Logger log = LoggerFactory.getLogger(RagMcpServer.class);

    private final EmbeddingService embeddingService;
    private final ExecutorService taskExecutor;

    public RagMcpServer(EmbeddingService embeddingService, ExecutorService taskExecutor) {
        this.embeddingService = embeddingService;
        this.taskExecutor = taskExecutor;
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
                String requestId = String.valueOf(request.getOrDefault("id", "0"));

                String jsonRpc;
                if ("tools/list".equals(method)) {
                    jsonRpc = buildToolsListResponse(requestId);
                } else if ("tools/call".equals(method)) {
                    jsonRpc = buildToolCallResponse(requestId, params);
                } else if ("initialize".equals(method)) {
                    jsonRpc = buildInitializeResponse(requestId);
                } else {
                    jsonRpc = buildErrorResponse(requestId, -32601,
                            "Method not found: " + method);
                }

                log.debug("MCP response: {}", jsonRpc);
                emitter.send(SseEmitter.event().data(jsonRpc));
                emitter.complete();
            } catch (Exception e) {
                log.error("MCP request error", e);
                try {
                    emitter.send(SseEmitter.event()
                            .data(buildErrorResponse("0", -32603, safeString(e.getMessage()))));
                } catch (IOException ignored) {}
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private String buildInitializeResponse(String id) {
        return String.format(
                "{\"jsonrpc\":\"2.0\",\"id\":%s,\"result\":{\"protocolVersion\":\"0.1.0\","
                        + "\"capabilities\":{\"tools\":{\"listChanged\":false}},"
                        + "\"serverInfo\":{\"name\":\"rag-mcp-server\",\"version\":\"0.1.0\"}}}",
                safeId(id));
    }

    private String buildToolsListResponse(String id) {
        return String.format(
                "{\"jsonrpc\":\"2.0\",\"id\":%s,\"result\":{\"tools\":["
                        + "{\"name\":\"search_knowledge_base\","
                        + "\"description\":\"搜索已上传的文档知识库\","
                        + "\"inputSchema\":{\"type\":\"object\",\"properties\":{"
                        + "\"query\":{\"type\":\"string\",\"description\":\"搜索关键词\"}},"
                        + "\"required\":[\"query\"]}}"
                        + "]}}",
                safeId(id));
    }

    private String buildToolCallResponse(String id, Map<String, Object> params) {
        String toolName = (String) params.getOrDefault("name", "");
        @SuppressWarnings("unchecked")
        Map<String, Object> args = (Map<String, Object>)
                params.getOrDefault("arguments", Map.of());

        String result;
        if ("search_knowledge_base".equals(toolName)) {
            String query = (String) args.getOrDefault("query", "");
            result = searchDocuments(query);
        } else {
            return buildErrorResponse(id, -32602,
                    "Unknown tool: " + safeString(toolName));
        }

        // 构建 content 数组格式（MCP 规范）
        String escaped = escapeJson(result);
        return String.format(
                "{\"jsonrpc\":\"2.0\",\"id\":%s,\"result\":{\"content\":["
                        + "{\"type\":\"text\",\"text\":\"%s\"}]}}",
                safeId(id), escaped);
    }

    private String buildErrorResponse(String id, int code, String message) {
        return String.format(
                "{\"jsonrpc\":\"2.0\",\"id\":%s,\"error\":{\"code\":%d,\"message\":\"%s\"}}",
                safeId(id), code, escapeJson(message));
    }

    private String searchDocuments(String query) {
        if (query == null || query.isBlank()) {
            return "请提供查询关键词";
        }
        List<TextSegment> segments = embeddingService.search(query, 5);
        if (segments.isEmpty()) {
            return "未找到相关文档";
        }
        return segments.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\n---\n"));
    }

    private static String safeString(String s) {
        return s == null ? "" : s;
    }

    private static String safeId(String id) {
        // 确保 id 是数字或字符串，防止注入
        return id.replaceAll("[^0-9]", "");
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
