package com.rag.document;

public record DocumentRecord(
        String id,
        String fileName,
        int segmentCount,
        long fileSize
) {}
