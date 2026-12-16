package com.intelliknow.repository;

import com.intelliknow.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // All messages of one chat, oldest first
    List<ChatMessage> findByConversationIdOrderById(Long conversationId);

    // Last 6 messages of one chat, newest first
    List<ChatMessage> findTop6ByConversationIdOrderByIdDesc(Long conversationId);

    // Deletes all messages of one chat
    void deleteByConversationId(Long conversationId);
}
