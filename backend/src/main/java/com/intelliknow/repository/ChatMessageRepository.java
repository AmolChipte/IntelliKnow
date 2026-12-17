package com.intelliknow.repository;

import com.intelliknow.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    // All messages of one chat, oldest first
    List<ChatMessage> findByConversationIdOrderByCreatedAt(UUID conversationId);

    // Last 6 messages of one chat, newest first
    List<ChatMessage> findTop6ByConversationIdOrderByCreatedAtDesc(UUID conversationId);
}
