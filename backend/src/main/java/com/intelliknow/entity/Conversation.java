package com.intelliknow.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title;
    private LocalDateTime createdAt = LocalDateTime.now();

    // Empty for an active chat
    private LocalDateTime deletedAt;

    // Gets the chat id
    public UUID getId() {
        return id;
    }

    // Sets the chat id
    public void setId(UUID id) {
        this.id = id;
    }

    // Gets the title shown in the sidebar
    public String getTitle() {
        return title;
    }

    // Sets the title, used for a new chat and for rename
    public void setTitle(String title) {
        this.title = title;
    }

    // Gets the date and time when the chat started
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
