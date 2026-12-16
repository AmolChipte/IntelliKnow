package com.intelliknow.dto;

public record ChatAnswer(
        Long conversationId,
        String answer,
        String sources,
        int inputTokens,
        int outputTokens) {
}
