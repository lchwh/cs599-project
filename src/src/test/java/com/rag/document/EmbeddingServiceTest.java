package com.rag.document;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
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
class EmbeddingServiceTest {

    @Mock
    private OpenAiEmbeddingModel embeddingModel;

    private EmbeddingService embeddingService;

    @BeforeEach
    void setUp() {
        when(embeddingModel.embed(any(TextSegment.class)))
                .thenReturn(Response.from(Embedding.from(new float[]{0.1f, 0.2f, 0.3f})));
        when(embeddingModel.embed(any(String.class)))
                .thenReturn(Response.from(Embedding.from(new float[]{0.1f, 0.2f, 0.3f})));

        embeddingService = new EmbeddingService(embeddingModel);
    }

    @Test
    void shouldEmbedSingleSegment() {
        embeddingService.embed("测试文本片段");
        List<TextSegment> results = embeddingService.search("测试", 10);
        assertEquals(1, results.size());
        assertEquals("测试文本片段", results.get(0).text());
    }

    @Test
    void shouldSearchReturnMatchingSegments() {
        embeddingService.embed("Java是编程语言");
        embeddingService.embed("Python是脚本语言");
        embeddingService.embed("今天天气不错");

        List<TextSegment> results = embeddingService.search("编程", 3);
        assertEquals(3, results.size());
    }

    @Test
    void shouldHandleNullQueryGracefully() {
        List<TextSegment> results = embeddingService.search(null, 5);
        assertTrue(results.isEmpty(), "null query should return empty list");
    }

    @Test
    void shouldReturnEmptyListForBlankQuery() {
        List<TextSegment> results = embeddingService.search("   ", 5);
        assertTrue(results.isEmpty(), "blank query should return empty list");
    }

    @Test
    void shouldLimitResultsByMaxResults() {
        embeddingService.embed("A");
        embeddingService.embed("B");
        embeddingService.embed("C");
        embeddingService.embed("D");
        embeddingService.embed("E");

        List<TextSegment> results = embeddingService.search("test", 2);
        assertEquals(2, results.size(), "should respect maxResults parameter");
    }
}
