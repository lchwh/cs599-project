package com.rag.mcp;

import com.rag.agent.AgentTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RagMcpServer.class)
class RagMcpServerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AgentTools agentTools;

    @MockBean
    private ExecutorService executorService;

    @BeforeEach
    void setUp() {
        doAnswer(invocation -> {
            ((Runnable) invocation.getArgument(0)).run();
            return null;
        }).when(executorService).execute(any(Runnable.class));
    }

    @Test
    void shouldRespondToToolsList() throws Exception {
        MvcResult result = mockMvc.perform(post("/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"tools/list\",\"id\":1}"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM));
    }

    @Test
    void shouldRespondToInitialize() throws Exception {
        MvcResult result = mockMvc.perform(post("/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"initialize\",\"id\":1}"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnErrorForUnknownMethod() throws Exception {
        MvcResult result = mockMvc.perform(post("/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"unknown_method\",\"id\":1}"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCallSearchTool() throws Exception {
        when(agentTools.searchKnowledgeBase(anyString()))
                .thenReturn("搜索结果内容");

        MvcResult result = mockMvc.perform(post("/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"tools/call\"," +
                                "\"params\":{\"name\":\"search_knowledge_base\"," +
                                "\"arguments\":{\"query\":\"测试\"}},\"id\":2}"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCallKnowledgeStatsTool() throws Exception {
        when(agentTools.knowledgeStats(anyString()))
                .thenReturn("知识库状态：共 5 个文档已上传");

        MvcResult result = mockMvc.perform(post("/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"tools/call\"," +
                                "\"params\":{\"name\":\"knowledge_stats\"," +
                                "\"arguments\":{\"query\":\"统计\"}},\"id\":3}"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCallGenerateSummaryTool() throws Exception {
        when(agentTools.generateSummary(anyString()))
                .thenReturn("摘要：这是一份RAG技术的结构化分析...");

        MvcResult result = mockMvc.perform(post("/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"tools/call\"," +
                                "\"params\":{\"name\":\"generate_summary\"," +
                                "\"arguments\":{\"content\":\"RAG相关内容\"}},\"id\":4}"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCallSubmitFeedbackTool() throws Exception {
        when(agentTools.submitFeedback(anyString()))
                .thenReturn("感谢您的反馈（踩），我们会持续改进回答质量。共收到 1 条反馈。");

        MvcResult result = mockMvc.perform(post("/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"tools/call\"," +
                                "\"params\":{\"name\":\"submit_feedback\"," +
                                "\"arguments\":{\"feedbackInfo\":\"回答不准确\"}},\"id\":5}"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnErrorForUnknownTool() throws Exception {
        MvcResult result = mockMvc.perform(post("/mcp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"method\":\"tools/call\"," +
                                "\"params\":{\"name\":\"unknown_tool\"," +
                                "\"arguments\":{}},\"id\":6}"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk());
    }
}
