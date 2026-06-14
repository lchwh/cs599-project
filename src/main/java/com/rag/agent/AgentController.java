package com.rag.agent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ExecutorService;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private static final Logger log = LoggerFactory.getLogger(AgentController.class);

    private final RagAgent ragAgent;
    private final ExecutorService taskExecutor;

    public AgentController(RagAgent ragAgent, ExecutorService taskExecutor) {
        this.ragAgent = ragAgent;
        this.taskExecutor = taskExecutor;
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

        taskExecutor.execute(() -> {
            try {
                String answer = ragAgent.chat(message);
                // 按句子切分发送，避免在数字中的小数点处切分
                String[] sentences = splitBySentenceEnd(answer);
                for (String sentence : sentences) {
                    String trimmed = sentence.trim();
                    if (!trimmed.isEmpty()) {
                        emitter.send(SseEmitter.event().data(trimmed));
                    }
                }
                emitter.send(SseEmitter.event().data("[DONE]"));
                emitter.complete();
            } catch (IOException e) {
                log.warn("SSE send failed, client may have disconnected: {}", e.getMessage());
                emitter.completeWithError(e);
            } catch (Exception e) {
                log.error("Agent stream error", e);
                try {
                    emitter.send(SseEmitter.event().data("[ERROR] 服务器内部错误"));
                } catch (IOException ignored) {}
                emitter.completeWithError(e);
            }
        });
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
