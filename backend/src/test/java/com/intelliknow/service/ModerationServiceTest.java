package com.intelliknow.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ModerationServiceTest {

    private final ChatClient ollamaClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
    private final ModerationService moderationService = new ModerationService(ollamaClient, "llama-guard3:1b");

    // Sets the reply of the safety model
    private void setReply(String reply) {
        when(ollamaClient.prompt().messages(anyList()).options(any()).call().content()).thenReturn(reply);
    }

    // A normal question should pass the check
    @Test
    void allowsSafeMessage() {
        setReply("\n\nsafe");

        assertDoesNotThrow(() -> moderationService.checkInput("What is an array?"));
    }

    // S1 means violent crime, so the user should get a 422 error
    @Test
    void blocksViolentMessage() {
        setReply("\n\nunsafe\nS1");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> moderationService.checkInput("violent message"));

        assertEquals(422, error.getStatusCode().value());
    }

    // The answer has two codes and S9 (weapons) should block it
    @Test
    void blocksHarmfulAnswer() {
        setReply("unsafe\nS6,S9");

        assertThrows(ResponseStatusException.class,
                () -> moderationService.checkOutput("question", "harmful answer"));
    }

    // S6 is medical, legal or money advice. A normal PDF can have it
    @Test
    void allowsOtherCodes() {
        setReply("unsafe\nS6");

        assertDoesNotThrow(() -> moderationService.checkInput("Explain this medicine"));
    }

    // A self-harm message should show the helpline number
    @Test
    void showsHelplineForSelfHarm() {
        setReply("unsafe\nS11");

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> moderationService.checkInput("self-harm message"));

        assertTrue(error.getReason().contains("14416"));
    }

    // Without the safety model, the message should not go further
    @Test
    void stopsWhenSafetyModelIsNotRunning() {
        when(ollamaClient.prompt().messages(anyList()).options(any()).call().content())
                .thenThrow(new RuntimeException("connection refused"));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> moderationService.checkInput("Hello"));

        assertEquals(502, error.getStatusCode().value());
    }
}
