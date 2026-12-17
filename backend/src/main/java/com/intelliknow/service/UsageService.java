package com.intelliknow.service;

import com.intelliknow.dto.UsageResponse;
import com.intelliknow.entity.TokenUsage;
import com.intelliknow.repository.TokenUsageRepository;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsageService {

    private final TokenUsageRepository usageRepository;

    // Spring gives the token usage repository here
    public UsageService(TokenUsageRepository usageRepository) {
        this.usageRepository = usageRepository;
    }

    // Saves the tokens used for one answer. Spring AI gives us the Usage object
    public TokenUsage save(String provider, Usage usage) {
        int inputTokens = usage.getPromptTokens();
        // Gemini also uses tokens for thinking and they are only in the total
        int outputTokens = usage.getTotalTokens() - inputTokens;

        return usageRepository.save(new TokenUsage(provider, inputTokens, outputTokens));
    }

    // Gets the total tokens of each provider
    public List<UsageResponse> getTotals() {
        return usageRepository.getTotals();
    }
}
