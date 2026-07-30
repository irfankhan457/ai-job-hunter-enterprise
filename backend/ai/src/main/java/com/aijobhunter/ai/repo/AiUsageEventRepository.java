package com.aijobhunter.ai.repo;

import com.aijobhunter.ai.domain.AiUsageEvent;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AiUsageEventRepository extends JpaRepository<AiUsageEvent, UUID> {

    @Query("""
            select coalesce(sum(e.promptTokens + e.completionTokens), 0)
            from AiUsageEvent e
            where e.tenantId = :tenantId and e.createdAt >= :since
            """)
    long sumTokensForTenantSince(UUID tenantId, Instant since);
}
