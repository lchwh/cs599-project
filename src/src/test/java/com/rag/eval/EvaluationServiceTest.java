package com.rag.eval;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.segment.TextSegment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvaluationServiceTest {

    @Mock
    private EmbeddingService embeddingService;

    private EvaluationService evaluationService;

    @BeforeEach
    void setUp() {
        evaluationService = new EvaluationService(embeddingService);
    }

    @Test
    void shouldReturnPerfectScoreWhenAllRelevant() {
        when(embeddingService.search(anyString(), anyInt()))
                .thenReturn(List.of(
                        TextSegment.from("RAG是检索增强生成技术"),
                        TextSegment.from("机器学习是AI的核心")
                ));

        EvaluationRequest.TestCase tc = new EvaluationRequest.TestCase(
                "测试查询",
                List.of("RAG", "机器学习"),
                List.of("doc1.txt")
        );
        EvaluationRequest req = new EvaluationRequest(3, List.of(tc));

        EvaluationResult result = evaluationService.evaluate(req);

        assertTrue(result.metrics().hitRate() >= 1.0, "perfect search should hit");
        assertTrue(result.metrics().mrr() >= 0.5, "first result is relevant");
    }

    @Test
    void shouldReturnZeroWhenNoRelevant() {
        when(embeddingService.search(anyString(), anyInt()))
                .thenReturn(List.of(TextSegment.from("无关内容1"), TextSegment.from("无关内容2")));

        EvaluationRequest.TestCase tc = new EvaluationRequest.TestCase(
                "查询", List.of("目标内容"), List.of("doc.txt"));
        EvaluationRequest req = new EvaluationRequest(5, List.of(tc));

        EvaluationResult result = evaluationService.evaluate(req);

        assertEquals(0.0, result.metrics().hitRate());
        assertEquals(0.0, result.metrics().recall());
        assertEquals(0.0, result.metrics().mrr());
    }

    @Test
    void shouldHandleEmptySearchResults() {
        when(embeddingService.search(anyString(), anyInt())).thenReturn(List.of());

        EvaluationRequest.TestCase tc = new EvaluationRequest.TestCase(
                "查询", List.of("目标"), List.of("doc.txt"));
        EvaluationRequest req = new EvaluationRequest(5, List.of(tc));

        EvaluationResult result = evaluationService.evaluate(req);

        assertEquals(0.0, result.metrics().hitRate());
        assertEquals(0.0, result.metrics().mrr());
    }

    @Test
    void shouldComputeRecallCorrectly() {
        // 3 relevant docs, only 2 retrieved
        when(embeddingService.search(anyString(), anyInt()))
                .thenReturn(List.of(
                        TextSegment.from("相关内容A"), TextSegment.from("无关内容"), TextSegment.from("相关内容B")
                ));

        EvaluationRequest.TestCase tc = new EvaluationRequest.TestCase(
                "查询", List.of("A", "B", "C"), List.of("doc.txt"));
        EvaluationRequest req = new EvaluationRequest(5, List.of(tc));

        EvaluationResult result = evaluationService.evaluate(req);

        assertEquals(2.0 / 3.0, result.metrics().recall(), 0.01);
    }

    @Test
    void shouldComputeMRRCorrectly() {
        // Relevant at position 2
        when(embeddingService.search(anyString(), anyInt()))
                .thenReturn(List.of(
                        TextSegment.from("无关1"), TextSegment.from("目标文档"), TextSegment.from("无关2")
                ));

        EvaluationRequest.TestCase tc = new EvaluationRequest.TestCase(
                "查询", List.of("目标"), List.of("doc.txt"));
        EvaluationRequest req = new EvaluationRequest(5, List.of(tc));

        EvaluationResult result = evaluationService.evaluate(req);

        assertEquals(0.5, result.metrics().mrr(), 0.01); // 1/2
        assertTrue(result.metrics().hitRate() > 0);
    }

    @Test
    void shouldAggregateMultipleQueries() {
        // Query 1: perfect
        when(embeddingService.search(eq("q1"), anyInt()))
                .thenReturn(List.of(TextSegment.from("目标A")));
        // Query 2: miss
        when(embeddingService.search(eq("q2"), anyInt()))
                .thenReturn(List.of(TextSegment.from("无关")));

        EvaluationRequest req = new EvaluationRequest(3, List.of(
                new EvaluationRequest.TestCase("q1", List.of("目标A"), List.of("doc.txt")),
                new EvaluationRequest.TestCase("q2", List.of("目标B"), List.of("doc.txt"))
        ));

        EvaluationResult result = evaluationService.evaluate(req);

        assertEquals(0.5, result.metrics().hitRate(), 0.01);
        assertEquals(2, result.details().size());
    }
}
