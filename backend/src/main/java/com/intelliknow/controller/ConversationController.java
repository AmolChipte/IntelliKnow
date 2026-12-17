package com.intelliknow.controller;

import com.intelliknow.dto.RenameRequest;
import com.intelliknow.entity.ChatMessage;
import com.intelliknow.entity.Conversation;
import com.intelliknow.service.ConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    // Spring gives the ConversationService object here
    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    // Gets all chats
    @GetMapping
    public List<Conversation> getAll() {
        return conversationService.getAll();
    }

    // Gets the messages of one chat
    @GetMapping("/{id}/messages")
    public List<ChatMessage> getMessages(@PathVariable UUID id) {
        return conversationService.getMessages(id);
    }

    // Renames a chat
    @PutMapping("/{id}")
    public Conversation rename(@PathVariable UUID id, @RequestBody RenameRequest request) {
        return conversationService.rename(id, request.title());
    }

    // Deletes a chat
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        conversationService.delete(id);
    }
}
