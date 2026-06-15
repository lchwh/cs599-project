package com.rag.document;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 共享的文档存储 Bean，供 DocumentController 和 AgentTools 共用。
 */
@Component
public class DocumentStore {

    private final Map<String, DocumentRecord> documents = new ConcurrentHashMap<>();

    public void save(DocumentRecord record) {
        documents.put(record.id(), record);
    }

    public DocumentRecord get(String id) {
        return documents.get(id);
    }

    public List<DocumentRecord> getAll() {
        return new ArrayList<>(documents.values());
    }

    public int count() {
        return documents.size();
    }

    public void remove(String id) {
        documents.remove(id);
    }

    public DocumentRecord removeDocument(String id) {
        return documents.remove(id);
    }
}
