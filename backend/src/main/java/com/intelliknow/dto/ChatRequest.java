package com.intelliknow.dto;

// conversationId is null for a new chat
// documentId is null when we want to search in all documents
public record ChatRequest(
        String message,
        String provider,
        Long conversationId,
        boolean useDocuments,
        Long documentId) {
}
