package com.intelliknow.service;

import com.intelliknow.entity.Conversation;
import com.intelliknow.repository.ChatMessageRepository;
import com.intelliknow.repository.ConversationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ConversationServiceTest {

    private static final UUID CHAT_ID = UUID.randomUUID();

    private final ConversationRepository conversationRepository = mock(ConversationRepository.class);
    private final ChatMessageRepository messageRepository = mock(ChatMessageRepository.class);
    private final ConversationService conversationService =
            new ConversationService(conversationRepository, messageRepository);

    // Soft delete should only update the chat and not remove anything
    @Test
    void deleteKeepsChatAndMessages() {
        Conversation conversation = new Conversation();
        when(conversationRepository.findByIdAndDeletedAtIsNull(CHAT_ID)).thenReturn(Optional.of(conversation));

        conversationService.delete(CHAT_ID);

        verify(conversationRepository).save(conversation);
        verify(conversationRepository, never()).delete(any());
        verifyNoInteractions(messageRepository);
    }

    @Test
    void deletedChatIsNotFound() {
        when(conversationRepository.findByIdAndDeletedAtIsNull(CHAT_ID)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> conversationService.getMessages(CHAT_ID));

        assertEquals(404, error.getStatusCode().value());
    }
}
