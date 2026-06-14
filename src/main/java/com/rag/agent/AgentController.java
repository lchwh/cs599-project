package com.rag.agent;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.Executors;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final RagAgent ragAgent;

    public AgentController(RagAgent ragAgent) {
        this.ragAgent = ragAgent;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "message 不能为空"));
        }
        String answer = ragAgent.chat(message);
        return ResponseEntity.ok(Map.of("answer", answer));
    }

    @PostMapping(value = "/chat/stream", produces = "text/event-stream")
    public SseEmitter chatStream(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            SseEmitter errorEmitter = new SseEmitter();
            errorEmitter.completeWithError(new IllegalArgumentException("message 不能为空"));
            return errorEmitter;
        }

        SseEmitter emitter = new SseEmitter(120000L);
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String answer = ragAgent.chat(message);
                String[] sentences = answer.split("(?<=[。！？.!?])");
                for (String sentence : sentences) {
                    String trimmed = sentence.trim();
                    if (!trimmed.isEmpty()) {
                        emitter.send(SseEmitter.event().data(trimmed));
                    }
                }
                emitter.send(SseEmitter.event().data("[DONE]"));
                emitter.complete();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });
        return emitter;
    }
}
