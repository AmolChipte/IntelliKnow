package com.intelliknow.service;

import com.intelliknow.entity.ChatMessage;
import com.intelliknow.entity.Conversation;
import com.intelliknow.repository.ChatMessageRepository;
import com.intelliknow.repository.ConversationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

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
        return conversationRepository.findAllByOrderByIdDesc();
    }

    // Gets all messages of one chat
    public List<ChatMessage> getMessages(Long id) {
        findById(id);
        return messageRepository.findByConversationIdOrderById(id);
    }

    // Opens the old chat, or makes a new one if there is no id
    public Conversation getOrCreate(Long id, String firstQuestion) {
        if (id != null) {
            return findById(id);
        }

        Conversation conversation = new Conversation();
        conversation.setTitle(makeShort(firstQuestion));
        return conversationRepository.save(conversation);
    }

    // Changes the title of a chat
    public Conversation rename(Long id, String title) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be empty.");
        }

        Conversation conversation = findById(id);
        conversation.setTitle(makeShort(title));
        return conversationRepository.save(conversation);
    }

    // Deletes a chat with all its messages
    @Transactional
    public void delete(Long id) {
        Conversation conversation = findById(id);
        messageRepository.deleteByConversationId(id);
        conversationRepository.delete(conversation);
    }

    // Finds a chat or sends a 404 error
    private Conversation findById(Long id) {
        return conversationRepository.findById(id)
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
