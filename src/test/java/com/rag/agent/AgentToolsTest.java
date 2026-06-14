package com.rag.agent;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.segment.TextSegment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgentToolsTest {

    @Mock
    private EmbeddingService embeddingService;

    @InjectMocks
    private AgentTools agentTools;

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
}
