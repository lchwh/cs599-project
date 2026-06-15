package com.rag.agent;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.ExecutorService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AgentController.class)
class AgentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RagAgent ragAgent;

    @MockBean
    private ExecutorService executorService;

    @MockBean
    private ToolCallListener toolCallListener;

    @Test
    void shouldReturnAgentResponse() throws Exception {
        when(ragAgent.chat("你好"))
                .thenReturn("你好！我是学习助手。");

        mockMvc.perform(post("/api/agent/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"你好\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("你好！我是学习助手。"));
    }

    @Test
    void shouldRejectEmptyMessage() throws Exception {
        mockMvc.perform(post("/api/agent/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingMessageField() throws Exception {
        mockMvc.perform(post("/api/agent/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldSupportMultiTurnChat() throws Exception {
        // Simulate two-turn conversation
        when(ragAgent.chat("你好"))
                .thenReturn("你好！我是学习助手。");
        when(ragAgent.chat("我叫小明"))
                .thenReturn("你好小明！");

        mockMvc.perform(post("/api/agent/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"你好\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/agent/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"我叫小明\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").exists());
    }

    @Test
    void shouldHandleLLMException() throws Exception {
        when(ragAgent.chat(org.mockito.ArgumentMatchers.anyString()))
                .thenThrow(new RuntimeException("LLM API timeout"));

        mockMvc.perform(post("/api/agent/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"触发异常\"}"))
                .andExpect(status().is5xxServerError());
    }
}
