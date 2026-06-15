package com.rag.agent;

import com.rag.document.DocumentStore;
import com.rag.document.EmbeddingService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AgentToolsTest {

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private DocumentStore documentStore;

    @Mock
    private OpenAiChatModel chatModel;

    @Mock
    private ToolCallListener toolCallListener;

    private AgentTools agentTools;

    @BeforeEach
    void setUp() {
        agentTools = new AgentTools(embeddingService, documentStore, chatModel, toolCallListener);
        when(embeddingService.search(null, 3)).thenReturn(List.of());
    }

    // ── 已有 Tool 测试 ──

    @Test
    void shouldSearchKnowledgeBase() {
        TextSegment segment = TextSegment.from("向量数据库是专门存储向量的数据库。");
        when(embeddingService.search(any(), anyInt())).thenReturn(List.of(segment));

        String result = agentTools.searchKnowledgeBase("什么是向量数据库");
        assertTrue(result.contains("向量数据库"));
    }

    @Test
    void shouldReturnNotFoundWhenKnowledgeBaseEmpty() {
        when(embeddingService.search(any(), anyInt())).thenReturn(List.of());

        String result = agentTools.searchKnowledgeBase("不存在的关键词");
        assertTrue(result.contains("未找到"));
    }

    @Test
    void shouldCalculateExpression() {
        assertEquals("14", agentTools.calculator("2 + 3 * 4"));
    }

    @Test
    void shouldReturnErrorForDivisionByZero() {
        String result = agentTools.calculator("1/0");
        assertTrue(result.contains("计算错误") || result.contains("无效"));
    }

    @Test
    void shouldReturnErrorForInvalidExpression() {
        String result = agentTools.calculator("abc");
        assertTrue(result.contains("计算错误"));
    }

    @Test
    void shouldHandleDeeplyNestedExpression() {
        String result = agentTools.calculator("(((1+2)*3))");
        assertEquals("9", result);
    }

    @Test
    void shouldHandleNullExpression() {
        String result = agentTools.calculator(null);
        assertTrue(result.contains("计算错误"));
    }

    @Test
    void shouldHandleEmptyExpression() {
        String result = agentTools.calculator("");
        assertTrue(result.contains("计算错误"));
    }

    @Test
    void shouldHandleNegativeNumbers() {
        String result = agentTools.calculator("0-5+3");
        assertEquals("-2", result);
    }

    @Test
    void shouldHandleChainedOperations() {
        String result = agentTools.calculator("1+2+3+4+5");
        assertEquals("15", result);
    }

    @Test
    void shouldHandleKnowledgeBaseEmptyQuery() {
        String result = agentTools.searchKnowledgeBase("");
        assertTrue(result.contains("未找到"),
                "empty query should return 'not found'");
    }

    @Test
    void shouldHandleKnowledgeBaseNullQuery() {
        when(embeddingService.search(null, 3)).thenReturn(List.of());
        String result = agentTools.searchKnowledgeBase(null);
        assertTrue(result.contains("未找到"),
                "null query should return 'not found'");
    }

    // ── Tool 3: knowledgeStats ──

    @Test
    void shouldReturnKnowledgeStats() {
        when(documentStore.count()).thenReturn(3);

        String result = agentTools.knowledgeStats("统计一下");
        assertTrue(result.contains("3"), "should report document count: " + result);
        assertTrue(result.contains("文档"), "should mention documents: " + result);
    }

    @Test
    void shouldReturnZeroStatsWhenEmpty() {
        when(documentStore.count()).thenReturn(0);

        String result = agentTools.knowledgeStats("");
        assertTrue(result.contains("0"), "should report zero: " + result);
    }

    // ── Tool 4: generateSummary ──

    @Test
    void shouldGenerateSummary() {
        AiMessage aiMsg = AiMessage.from("摘要：RAG是检索增强生成技术。");
        when(chatModel.generate(any(UserMessage.class)))
                .thenReturn(Response.from(aiMsg));

        String result = agentTools.generateSummary("RAG是检索增强生成技术，它结合了检索和生成。");
        assertTrue(result.contains("RAG"));
    }

    @Test
    void shouldHandleEmptySummaryInput() {
        String result = agentTools.generateSummary("");
        assertTrue(result.contains("空"),
                "should return error for empty input: " + result);
    }

    @Test
    void shouldHandleNullSummaryInput() {
        String result = agentTools.generateSummary(null);
        assertTrue(result.contains("空"),
                "should return error for null input: " + result);
    }

    // ── Tool 5: submitFeedback ──

    @Test
    void shouldRecordFeedback() {
        String result = agentTools.submitFeedback("回答不准确，数据过时");
        assertTrue(result.contains("感谢"), "should thank user: " + result);
        assertTrue(result.contains("踩"), "should detect negative feedback: " + result);
    }

    @Test
    void shouldHandleNullFeedback() {
        String result = agentTools.submitFeedback(null);
        assertTrue(result.contains("空"),
                "should reject null feedback: " + result);
    }

    @Test
    void shouldHandleEmptyFeedback() {
        String result = agentTools.submitFeedback("");
        assertTrue(result.contains("空"),
                "should reject empty feedback: " + result);
    }

    @Test
    void shouldDetectPositiveFeedback() {
        String result = agentTools.submitFeedback("回答很准确，太好了");
        assertTrue(result.contains("赞"), "should detect positive feedback: " + result);
    }
}
