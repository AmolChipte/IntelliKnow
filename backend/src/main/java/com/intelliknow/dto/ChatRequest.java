package com.intelliknow.dto;

import java.util.UUID;

// conversationId is null for a new chat
// documentId is null when we want to search in all documents
public record ChatRequest(
        String message,
        String provider,
        UUID conversationId,
        boolean useDocuments,
        UUID documentId) {
}
