package com.intelliknow.service;

import com.intelliknow.dto.ChatAnswerResponse;
import com.intelliknow.dto.ChatRequest;
import com.intelliknow.entity.ChatMessage;
import com.intelliknow.entity.Conversation;
import com.intelliknow.entity.TokenUsage;
import com.intelliknow.repository.ChatMessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.document.Document;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ChatClient geminiClient;
    private final ChatClient ollamaClient;
    private final SearchService searchService;
    private final ConversationService conversationService;
    private final ChatMessageRepository messageRepository;
    private final UsageService usageService;
    private final ModerationService moderationService;

    // Spring gives both AI clients and the other services here
    public ChatService(ChatClient geminiClient, ChatClient ollamaClient, SearchService searchService,
                       ConversationService conversationService, ChatMessageRepository messageRepository,
                       UsageService usageService, ModerationService moderationService) {
        this.geminiClient = geminiClient;
        this.ollamaClient = ollamaClient;
        this.searchService = searchService;
        this.conversationService = conversationService;
        this.messageRepository = messageRepository;
        this.usageService = usageService;
        this.moderationService = moderationService;
    }

    // Gets the answer from the AI and saves the question and answer
    public ChatAnswerResponse sendMessage(ChatRequest request) {
        String question = request.message();
        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please type a message.");
        }

        // Stop before using the AI if the chat is deleted
        if (request.conversationId() != null) {
            conversationService.findById(request.conversationId());
        }

        moderationService.checkInput(question);

        List<Message> oldMessages = getOldMessages(request.conversationId());
        String prompt = question;
        String sources = "";

        if (request.useDocuments()) {
            List<Document> parts = searchDocuments(getSearchText(question, oldMessages), request.documentId());
            prompt = searchService.buildPrompt(question, parts);
            sources = searchService.getSources(parts);
        }

        ChatResponse response = askAi(request.provider(), oldMessages, prompt);
        String answer = response.getResult().getOutput().getText();
        TokenUsage usage = usageService.save(request.provider(), response.getMetadata().getUsage());

        moderationService.checkOutput(question, answer);

        Conversation conversation = conversationService.getOrCreate(request.conversationId(), question);
        saveMessages(conversation.getId(), question, answer, sources, usage);

        return new ChatAnswerResponse(conversation.getId(), answer, sources,
                usage.getInputTokens(), usage.getOutputTokens());
    }

    // Saves the question and the answer in the chat history
    private void saveMessages(UUID conversationId, String question, String answer, String sources, TokenUsage usage) {
        messageRepository.save(new ChatMessage(conversationId, "user", question, ""));

        ChatMessage answerMessage = new ChatMessage(conversationId, "assistant", answer, sources);
        answerMessage.setInputTokens(usage.getInputTokens());
        answerMessage.setOutputTokens(usage.getOutputTokens());
        messageRepository.save(answerMessage);
    }

    // Gets the last messages so that the AI remembers the chat
    private List<Message> getOldMessages(UUID conversationId) {
        List<Message> messages = new ArrayList<>();
        if (conversationId == null) {
            return messages;
        }

        for (ChatMessage message : messageRepository.findTop6ByConversationIdOrderByCreatedAtDesc(conversationId)) {
            // The newest message comes first from the database, so we add each one at the start
            if (message.getRole().equals("user")) {
                messages.add(0, new UserMessage(message.getContent()));
            } else {
                messages.add(0, new AssistantMessage(message.getContent()));
            }
        }
        return messages;
    }

    // A short reply like "yes" finds nothing useful in the PDF, so we add the earlier questions to it
    private String getSearchText(String question, List<Message> oldMessages) {
        if (question.length() > 30) {
            return question;
        }

        String searchText = "";
        for (Message message : oldMessages) {
            if (message instanceof UserMessage) {
                searchText = searchText + message.getText() + "\n";
            }
        }
        return searchText + question;
    }

    // Searches the uploaded PDFs for text related to the question
    private List<Document> searchDocuments(String searchText, UUID documentId) {
        List<Document> parts;
        try {
            parts = searchService.search(searchText, documentId);
        } catch (Exception e) {
            log.error("Document search failed", e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Could not search the documents. Check that Ollama is running and nomic-embed-text is downloaded.");
        }

        if (parts.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload a PDF first.");
        }
        return parts;
    }

    // Sends the messages to the selected AI provider
    private ChatResponse askAi(String provider, List<Message> oldMessages, String prompt) {
        ChatClient client = getClient(provider);
        List<Message> messages = new ArrayList<>(oldMessages);
        messages.add(new UserMessage(prompt));

        try {
            log.info("Sending question to {}", provider);
            return client.prompt().messages(messages).call().chatResponse();
        } catch (Exception e) {
            log.error("{} did not answer", provider, e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, getAiErrorMessage(provider));
        }
    }

    // Gets the client of the AI selected in the dropdown
    private ChatClient getClient(String provider) {
        if ("gemini".equals(provider)) {
            return geminiClient;
        }
        if ("ollama".equals(provider)) {
            return ollamaClient;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown AI provider.");
    }

    // Tells the user what to check when the AI does not answer
    private String getAiErrorMessage(String provider) {
        if (provider.equals("gemini")) {
            return "Gemini did not answer. Check GEMINI_API_KEY in the .env file.";
        }
        return "Ollama did not answer. Check that it is running and the model is downloaded.";
    }
}
