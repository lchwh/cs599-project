package com.rag.document;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private final OpenAiEmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    public EmbeddingService(OpenAiEmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = new InMemoryEmbeddingStore<>();
    }

    public void embed(String segment) {
        embed(segment, null);
    }

    public void embed(String segment, String source) {
        TextSegment textSegment = source != null
                ? TextSegment.from(segment, dev.langchain4j.data.document.Metadata.from("source", source))
                : TextSegment.from(segment);
        Embedding embedding = embeddingModel.embed(textSegment).content();
        embeddingStore.add(embedding, textSegment);
    }

    /**
     * 批量嵌入——按 DashScope 限制每批最多 10 条，分批发送。
     */
    public int embedBatch(List<String> segments, String source) {
        if (segments == null || segments.isEmpty()) return 0;
        List<TextSegment> textSegments = segments.stream()
                .map(s -> source != null
                        ? TextSegment.from(s, dev.langchain4j.data.document.Metadata.from("source", source))
                        : TextSegment.from(s))
                .toList();

        int total = 0;
        int batchSize = 10; // DashScope API limit
        for (int i = 0; i < textSegments.size(); i += batchSize) {
            int end = Math.min(i + batchSize, textSegments.size());
            List<TextSegment> batch = textSegments.subList(i, end);
            List<Embedding> embeddings = embeddingModel.embedAll(batch).content();
            for (int j = 0; j < embeddings.size(); j++) {
                embeddingStore.add(embeddings.get(j), batch.get(j));
            }
            total += embeddings.size();
        }
        return total;
    }

    public List<TextSegment> search(String query, int maxResults) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(maxResults)
                .build();
        return embeddingStore.search(request).matches()
                .stream()
                .map(match -> match.embedded())
                .toList();
    }

    public EmbeddingStore<TextSegment> getStore() {
        return embeddingStore;
    }
}
