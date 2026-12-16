package com.intelliknow.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    // Client used to talk to Google Gemini
    @Bean
    public ChatClient geminiClient(GoogleGenAiChatModel geminiModel) {
        return ChatClient.create(geminiModel);
    }

    // Client used to talk to the local Ollama model
    @Bean
    public ChatClient ollamaClient(OllamaChatModel ollamaModel) {
        return ChatClient.create(ollamaModel);
    }
}
