package com.rag.agent;

import java.time.LocalDateTime;

/**
 * 用户反馈记录。
 */
public record FeedbackRecord(
        String id,
        String content,
        String type,   // "positive" or "negative"
        LocalDateTime timestamp
) {}
