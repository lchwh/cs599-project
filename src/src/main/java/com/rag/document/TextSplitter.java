package com.rag.document;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class TextSplitter {

    private final int maxSize;
    private final int overlap;

    public TextSplitter(int maxSize, int overlap) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be positive, got: " + maxSize);
        }
        if (overlap < 0) {
            throw new IllegalArgumentException("overlap must be non-negative, got: " + overlap);
        }
        if (overlap >= maxSize) {
            throw new IllegalArgumentException(
                    "overlap (" + overlap + ") must be smaller than maxSize (" + maxSize + ")");
        }
        this.maxSize = maxSize;
        this.overlap = overlap;
    }

    public TextSplitter() {
        this(200, 50);
    }

    public List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        // 按段落切分——优先双换行，否则单换行
        String[] paragraphs = text.split("\\r?\\n\\r?\\n");
        if (paragraphs.length <= 1) {
            paragraphs = text.split("\\r?\\n");
        }
        List<String> segments = new ArrayList<>();

        for (String paragraph : paragraphs) {
            String trimmed = paragraph.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            if (trimmed.length() <= maxSize) {
                segments.add(trimmed);
            } else {
                List<String> subSegments = splitLongText(trimmed);
                segments.addAll(subSegments);
            }
        }

        return segments;
    }

    private List<String> splitLongText(String text) {
        List<String> result = new ArrayList<>();
        // 按句号、问号、感叹号切分，避免在数字小数点、URL中的句点处切分
        String[] sentences = text.split("(?<=[。！？])(?![」』）)])|(?<=[.!?])(?=\\s+|$)");
        StringBuilder current = new StringBuilder();

        for (String sentence : sentences) {
            if (current.length() + sentence.length() > maxSize && current.length() > 0) {
                result.add(current.toString().trim());
                if (overlap > 0 && current.length() > overlap) {
                    current = new StringBuilder(current.substring(current.length() - overlap));
                } else {
                    current = new StringBuilder();
                }
            }
            current.append(sentence);
        }

        if (current.length() > 0) {
            result.add(current.toString().trim());
        }

        return result;
    }
}
