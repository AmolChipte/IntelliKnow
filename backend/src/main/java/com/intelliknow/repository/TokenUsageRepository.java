package com.intelliknow.repository;

import com.intelliknow.dto.UsageResponse;
import com.intelliknow.entity.TokenUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface TokenUsageRepository extends JpaRepository<TokenUsage, UUID> {

    // Adds up the tokens of each provider
    @Query("""
            select new com.intelliknow.dto.UsageResponse(
                u.provider, count(u), sum(u.inputTokens), sum(u.outputTokens))
            from TokenUsage u
            group by u.provider
            order by u.provider
            """)
    List<UsageResponse> getTotals();
}
