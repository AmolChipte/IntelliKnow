package com.intelliknow.service;

import com.intelliknow.entity.ChatMessage;
import com.intelliknow.entity.Conversation;
import com.intelliknow.repository.ChatMessageRepository;
import com.intelliknow.repository.ConversationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;

    // Spring gives the chat and message repositories here
    public ConversationService(ConversationRepository conversationRepository,
                               ChatMessageRepository messageRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    // Gets all chats for the sidebar
    public List<Conversation> getAll() {
        return conversationRepository.findByDeletedAtIsNullOrderByCreatedAtDesc();
    }

    // Gets all messages of one chat
    public List<ChatMessage> getMessages(UUID id) {
        findById(id);
        return messageRepository.findByConversationIdOrderByCreatedAt(id);
    }

    // Opens the old chat, or makes a new one if there is no id
    public Conversation getOrCreate(UUID id, String firstQuestion) {
        if (id != null) {
            return findById(id);
        }

        Conversation conversation = new Conversation();
        conversation.setTitle(makeShort(firstQuestion));
        return conversationRepository.save(conversation);
    }

    // Changes the title of a chat
    public Conversation rename(UUID id, String title) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be empty.");
        }

        Conversation conversation = findById(id);
        conversation.setTitle(makeShort(title));
        return conversationRepository.save(conversation);
    }

    // Soft delete: the chat is hidden, but it stays in the database with its messages
    public void delete(UUID id) {
        Conversation conversation = findById(id);
        conversation.setDeletedAt(LocalDateTime.now());
        conversationRepository.save(conversation);
    }

    // Finds a chat or sends a 404 error
    public Conversation findById(UUID id) {
        return conversationRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat not found."));
    }

    // Keeps the title small enough for the sidebar
    private String makeShort(String text) {
        if (text.length() > 50) {
            return text.substring(0, 50) + "...";
        }
        return text;
    }
}
