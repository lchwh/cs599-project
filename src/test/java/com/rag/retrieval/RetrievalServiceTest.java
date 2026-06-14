package com.rag.retrieval;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RetrievalServiceTest {

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private OpenAiChatModel chatModel;

    @InjectMocks
    private RetrievalService retrievalService;

    @Test
    void shouldReturnNoDocsMessageWhenStoreEmpty() {
        when(embeddingService.search(any(), anyInt())).thenReturn(List.of());

        String result = retrievalService.query("什么是RAG?");
        assertTrue(result.contains("请先上传文档") || result.contains("未找到"));
    }

    @Test
    void shouldReturnAnswerWhenDocsFound() {
        TextSegment segment = TextSegment.from("RAG是检索增强生成技术。");
        when(embeddingService.search(any(), anyInt())).thenReturn(List.of(segment));
        AiMessage aiMessage = AiMessage.from("根据文档，RAG是检索增强生成技术。");
        when(chatModel.generate(ArgumentMatchers.<UserMessage>any()))
                .thenReturn(Response.from(aiMessage));

        String result = retrievalService.query("什么是RAG?");
        assertTrue(result.contains("RAG"));
    }
}
