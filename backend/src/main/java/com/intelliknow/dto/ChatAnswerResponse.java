package com.intelliknow.dto;

import java.util.UUID;

public record ChatAnswerResponse(
        UUID conversationId,
        String answer,
        String sources,
        int inputTokens,
        int outputTokens) {
}
