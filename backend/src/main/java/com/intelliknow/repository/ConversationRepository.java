package com.intelliknow.repository;

import com.intelliknow.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    // Active chats, newest first
    List<Conversation> findByDeletedAtIsNullOrderByCreatedAtDesc();

    // One chat, only if it is not deleted
    Optional<Conversation> findByIdAndDeletedAtIsNull(UUID id);
}
