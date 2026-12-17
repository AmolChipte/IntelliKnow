package com.intelliknow.controller;

import com.intelliknow.dto.ChatAnswerResponse;
import com.intelliknow.dto.ChatRequest;
import com.intelliknow.dto.ProviderResponse;
import com.intelliknow.service.ChatService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    @Value("${spring.ai.google.genai.api-key}")
    private String geminiKey;

    @Value("${spring.ai.google.genai.chat.model}")
    private String geminiModel;

    @Value("${spring.ai.ollama.chat.model}")
    private String ollamaModel;

    // Spring gives the ChatService object here
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // Sends a question to the AI
    @PostMapping
    public ChatAnswerResponse sendMessage(@RequestBody ChatRequest request) {
        return chatService.sendMessage(request);
    }

    // Gives the AI providers for the dropdown, Gemini is ready only when the key is added
    @GetMapping("/providers")
    public List<ProviderResponse> getProviders() {
        boolean geminiReady = !geminiKey.isBlank() && !geminiKey.equals("not-set");
        return List.of(
                new ProviderResponse("ollama", ollamaModel, true),
                new ProviderResponse("gemini", geminiModel, geminiReady));
    }
}
