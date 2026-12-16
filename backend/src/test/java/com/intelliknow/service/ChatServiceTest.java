package com.intelliknow.service;

import com.intelliknow.dto.ChatAnswer;
import com.intelliknow.dto.ChatRequest;
import com.intelliknow.entity.ChatMessage;
import com.intelliknow.entity.Conversation;
import com.intelliknow.entity.TokenUsage;
import com.intelliknow.repository.ChatMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.document.Document;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatServiceTest {

    private final ChatClient geminiClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
    private final ChatClient ollamaClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
    private final SearchService searchService = mock(SearchService.class);
    private final ConversationService conversationService = mock(ConversationService.class);
    private final ChatMessageRepository messageRepository = mock(ChatMessageRepository.class);
    private final UsageService usageService = mock(UsageService.class);
    private final ModerationService moderationService = mock(ModerationService.class);

    private final ChatService chatService = new ChatService(geminiClient, ollamaClient, searchService,
            conversationService, messageRepository, usageService, moderationService);

    // Sets a fake chat and fake token count before each test
    @BeforeEach
    void setUp() {
        Conversation conversation = new Conversation();
        conversation.setId(1L);
        when(conversationService.getOrCreate(any(), any())).thenReturn(conversation);
        when(usageService.save(any(), any())).thenReturn(new TokenUsage("ollama", 100, 20));
    }

    // Makes a fake AI answer
    private ChatResponse makeResponse(String text) {
        return new ChatResponse(List.of(new Generation(new AssistantMessage(text))));
    }

    // The answer should come from the provider that the user selected
    @Test
    void usesSelectedProvider() {
        when(geminiClient.prompt().messages(anyList()).call().chatResponse()).thenReturn(makeResponse("Hi from Gemini"));

        ChatAnswer answer = chatService.sendMessage(new ChatRequest("Hello", "gemini", null, false, null));

        assertEquals("Hi from Gemini", answer.answer());
        assertEquals(1L, answer.conversationId());
        assertEquals(100, answer.inputTokens());
        assertEquals(20, answer.outputTokens());
        verify(messageRepository, times(2)).save(any(ChatMessage.class));
    }

    // A message with only spaces should give a 400 error
    @Test
    void doesNotAcceptEmptyMessage() {
        ChatRequest request = new ChatRequest("  ", "ollama", null, false, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> chatService.sendMessage(request));

        assertEquals(400, error.getStatusCode().value());
    }

    // A harmful message should never reach the AI
    @Test
    void doesNotSendHarmfulMessage() {
        doThrow(new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "blocked"))
                .when(moderationService).checkInput("harmful");

        assertThrows(ResponseStatusException.class,
                () -> chatService.sendMessage(new ChatRequest("harmful", "gemini", null, false, null)));

        verify(geminiClient, never()).prompt();
    }

    // A harmful answer should not be saved in the chat
    @Test
    void doesNotSaveHarmfulAnswer() {
        when(geminiClient.prompt().messages(anyList()).call().chatResponse()).thenReturn(makeResponse("harmful answer"));
        doThrow(new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "blocked"))
                .when(moderationService).checkOutput("Hello", "harmful answer");

        assertThrows(ResponseStatusException.class,
                () -> chatService.sendMessage(new ChatRequest("Hello", "gemini", null, false, null)));

        verify(messageRepository, never()).save(any());
    }

    // Nothing should be saved when the AI is not working
    @Test
    void doesNotSaveWhenAiFails() {
        when(ollamaClient.prompt().messages(anyList()).call().chatResponse())
                .thenThrow(new RuntimeException("connection refused"));
        ChatRequest request = new ChatRequest("Hello", "ollama", null, false, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> chatService.sendMessage(request));

        assertEquals(502, error.getStatusCode().value());
        verify(messageRepository, never()).save(any());
    }

    // "Yes" alone cannot be searched, so the earlier question is added
    @Test
    void addsOldQuestionToShortReply() {
        List<Document> parts = List.of(new Document("Array questions", Map.of()));
        when(messageRepository.findTop6ByConversationIdOrderByIdDesc(1L)).thenReturn(List.of(
                new ChatMessage(1L, "assistant", "Do you want the answers?", ""),
                new ChatMessage(1L, "user", "Give me array questions", "")));
        when(searchService.search("Give me array questions\nYes", 5L)).thenReturn(parts);
        when(searchService.buildPrompt("Yes", parts)).thenReturn("prompt with text");
        when(searchService.getSources(parts)).thenReturn("exam.pdf, page 6");
        when(ollamaClient.prompt().messages(anyList()).call().chatResponse()).thenReturn(makeResponse("Here are the answers"));

        ChatAnswer answer = chatService.sendMessage(new ChatRequest("Yes", "ollama", 1L, true, 5L));

        assertEquals("exam.pdf, page 6", answer.sources());
    }

    // The answer should have the PDF page it came from
    @Test
    void returnsSourcesWhenDocumentsAreUsed() {
        List<Document> parts = List.of(new Document("Java has classes", Map.of()));
        when(searchService.search("What is Java?", 5L)).thenReturn(parts);
        when(searchService.buildPrompt("What is Java?", parts)).thenReturn("prompt with text");
        when(searchService.getSources(parts)).thenReturn("java.pdf, page 1");
        when(ollamaClient.prompt().messages(anyList()).call().chatResponse()).thenReturn(makeResponse("A language"));

        ChatAnswer answer = chatService.sendMessage(new ChatRequest("What is Java?", "ollama", null, true, 5L));

        assertEquals("java.pdf, page 1", answer.sources());
    }
}
