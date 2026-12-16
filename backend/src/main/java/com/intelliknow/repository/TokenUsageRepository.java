package com.intelliknow.repository;

import com.intelliknow.dto.UsageTotal;
import com.intelliknow.entity.TokenUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TokenUsageRepository extends JpaRepository<TokenUsage, Long> {

    // Adds up the tokens of each provider
    @Query("""
            select new com.intelliknow.dto.UsageTotal(
                u.provider, count(u), sum(u.inputTokens), sum(u.outputTokens))
            from TokenUsage u
            group by u.provider
            order by u.provider
            """)
    List<UsageTotal> getTotals();
}
