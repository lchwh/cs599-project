package com.rag.agent;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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
}
