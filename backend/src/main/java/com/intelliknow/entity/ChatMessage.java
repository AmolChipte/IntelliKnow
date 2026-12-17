package com.intelliknow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID conversationId;

    // "user" or "assistant"
    private String role;

    @Column(columnDefinition = "text")
    private String content;

    @Column(columnDefinition = "text")
    private String sources;

    // Empty for user messages and for old answers saved before token tracking
    private Integer inputTokens;
    private Integer outputTokens;

    // UUIDs are random, so messages are sorted by time
    private LocalDateTime createdAt = LocalDateTime.now();

    // JPA needs an empty constructor
    public ChatMessage() {
    }

    // Makes a new message before saving it
    public ChatMessage(UUID conversationId, String role, String content, String sources) {
        this.conversationId = conversationId;
        this.role = role;
        this.content = content;
        this.sources = sources;
    }

    // Gets the message id
    public UUID getId() {
        return id;
    }

    // Gets the id of the chat that has this message
    public UUID getConversationId() {
        return conversationId;
    }

    // Tells who wrote the message, user or assistant
    public String getRole() {
        return role;
    }

    // Gets the message text
    public String getContent() {
        return content;
    }

    // Gets the PDF pages used for the answer
    public String getSources() {
        return sources;
    }

    // Gets the tokens sent to the AI
    public Integer getInputTokens() {
        return inputTokens;
    }

    // Sets the tokens sent to the AI
    public void setInputTokens(Integer inputTokens) {
        this.inputTokens = inputTokens;
    }

    // Gets the tokens used by the AI to answer
    public Integer getOutputTokens() {
        return outputTokens;
    }

    // Sets the tokens used by the AI to answer
    public void setOutputTokens(Integer outputTokens) {
        this.outputTokens = outputTokens;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
