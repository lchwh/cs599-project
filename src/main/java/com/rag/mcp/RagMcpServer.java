package com.rag.mcp;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/mcp")
public class RagMcpServer {

    private final EmbeddingService embeddingService;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public RagMcpServer(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    /**
     * MCP JSON-RPC 端点 — SSE 方式返回结果
     */
    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter handleMcpRequest(@RequestBody Map<String, Object> request) {
        SseEmitter emitter = new SseEmitter(60000L);

        executor.execute(() -> {
            try {
                String method = (String) request.get("method");
                @SuppressWarnings("unchecked")
                Map<String, Object> params = (Map<String, Object>)
                        request.getOrDefault("params", Map.of());
                String requestId = (String) request.getOrDefault("id", "0");

                String result;
                if ("tools/call".equals(method)) {
                    String toolName = (String) params.get("name");
                    @SuppressWarnings("unchecked")
                    Map<String, Object> args = (Map<String, Object>)
                            params.getOrDefault("arguments", Map.of());

                    if ("search_knowledge_base".equals(toolName)) {
                        result = searchDocuments((String) args.get("query"));
                    } else {
                        result = "未知工具: " + toolName;
                    }
                } else if ("tools/list".equals(method)) {
                    result = """
                            {"tools":[{"name":"search_knowledge_base",\
                            "description":"搜索已上传的文档知识库"}]}""";
                } else {
                    result = "未知方法: " + method;
                }

                String jsonRpc = String.format(
                        "{\"jsonrpc\":\"2.0\",\"id\":\"%s\",\"result\":%s}", requestId,
                        result.startsWith("{") ? result : "\"" + result.replace("\"", "\\\"") + "\"");
                emitter.send(SseEmitter.event().data(jsonRpc));
                emitter.complete();
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event()
                            .data("{\"jsonrpc\":\"2.0\",\"error\":{\"message\":\"" + e.getMessage() + "\"}}"));
                } catch (IOException ignored) {}
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private String searchDocuments(String query) {
        List<TextSegment> segments = embeddingService.search(query, 3);
        if (segments.isEmpty()) {
            return "未找到相关文档";
        }
        return segments.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\\n---\\n"));
    }
}
