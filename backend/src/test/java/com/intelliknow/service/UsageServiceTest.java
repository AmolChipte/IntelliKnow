package com.intelliknow.service;

import com.intelliknow.entity.TokenUsage;
import com.intelliknow.repository.TokenUsageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.metadata.DefaultUsage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UsageServiceTest {

    private final TokenUsageRepository usageRepository = mock(TokenUsageRepository.class);
    private final UsageService usageService = new UsageService(usageRepository);

    // 100 input + 20 answer + 30 thinking = 150 total
    @Test
    void countsThinkingTokensAsOutput() {
        when(usageRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        TokenUsage usage = usageService.save("gemini", new DefaultUsage(100, 20, 150));

        assertEquals(100, usage.getInputTokens());
        assertEquals(50, usage.getOutputTokens());
    }
}
