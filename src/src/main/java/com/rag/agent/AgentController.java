package com.rag.agent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import dev.langchain4j.service.TokenStream;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private static final Logger log = LoggerFactory.getLogger(AgentController.class);

    private final RagAgent ragAgent;
    private final ExecutorService taskExecutor;
    private final ToolCallListener toolCallListener;

    public AgentController(RagAgent ragAgent, ExecutorService taskExecutor,
                           ToolCallListener toolCallListener) {
        this.ragAgent = ragAgent;
        this.taskExecutor = taskExecutor;
        this.toolCallListener = toolCallListener;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message 不能为空");
        }
        log.info("Agent chat: {}", message.substring(0, Math.min(50, message.length())));
        String answer = ragAgent.chat(message);
        return ResponseEntity.ok(Map.of("answer", answer));
    }

    @PostMapping(value = "/chat/stream", produces = "text/event-stream")
    public SseEmitter chatStream(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message 不能为空");
        }
        log.info("Agent stream chat: {}", message.substring(0, Math.min(50, message.length())));

        SseEmitter emitter = new SseEmitter(120000L);
        emitter.onCompletion(() -> log.debug("SSE stream completed"));
        emitter.onTimeout(() -> log.warn("SSE stream timed out"));

        // 订阅工具调用事件，通过 SSE 推送
        Consumer<ToolCallEvent> toolEventConsumer = event -> {
            try {
                String data = "[TOOL_" + event.type().toUpperCase() + "] "
                        + event.toolName() + " | " + event.output();
                emitter.send(SseEmitter.event().data(data));
            } catch (IOException e) {
                log.debug("SSE tool event send failed: {}", e.getMessage());
            }
        };
        toolCallListener.subscribe(toolEventConsumer);

        // 真流式：TokenStream 逐 token 推送
        TokenStream tokenStream = ragAgent.chatStream(message);
        tokenStream
            .onNext(token -> {
                try {
                    emitter.send(SseEmitter.event().data(token));
                } catch (IOException e) {
                    log.debug("SSE token send failed: {}", e.getMessage());
                }
            })
            .onComplete(response -> {
                try {
                    emitter.send(SseEmitter.event().data("[DONE]"));
                    emitter.complete();
                } catch (IOException e) {
                    emitter.completeWithError(e);
                }
                toolCallListener.unsubscribe(toolEventConsumer);
            })
            .onError(error -> {
                log.error("Agent stream error", error);
                try {
                    emitter.send(SseEmitter.event().data("[ERROR] 服务器内部错误"));
                } catch (IOException ignored) {}
                emitter.completeWithError(error);
                toolCallListener.unsubscribe(toolEventConsumer);
            })
            .start();
        return emitter;
    }

    /**
     * 按句子结尾切分，同时避免在数字、URL、缩写中的句点处切分
     */
    static String[] splitBySentenceEnd(String text) {
        if (text == null || text.isBlank()) {
            return new String[0];
        }
        // 在中文句号、问号、感叹号、英文句号前有空格或换行时切分
        return text.split("(?<=[。！？])(?![」』）)])|(?<=[.!?])(?=\\s+|$)");
    }
}
