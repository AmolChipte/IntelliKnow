package com.intelliknow.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;
import java.util.UUID;

// One row for each AI answer. It stays here even if the chat is deleted
@Entity
public class TokenUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String provider;
    private int inputTokens;
    private int outputTokens;
    private LocalDateTime createdAt = LocalDateTime.now();

    // JPA needs an empty constructor
    public TokenUsage() {
    }

    // Makes a new row for one AI answer
    public TokenUsage(String provider, int inputTokens, int outputTokens) {
        this.provider = provider;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
    }

    // Gets the row id
    public UUID getId() {
        return id;
    }

    // Gets the AI name, gemini or ollama
    public String getProvider() {
        return provider;
    }

    // Gets the tokens sent to the AI
    public int getInputTokens() {
        return inputTokens;
    }

    // Gets the tokens used by the AI to answer
    public int getOutputTokens() {
        return outputTokens;
    }

    // Gets the date and time of the answer
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
