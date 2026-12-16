package com.intelliknow.repository;

import com.intelliknow.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    // Newest chat comes first
    List<Conversation> findAllByOrderByIdDesc();
}
