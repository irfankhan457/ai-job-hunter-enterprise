package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.coverletterintelligence.application.port.CoverLetterIdempotencyPort;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CoverLetterRetentionRepositoryAdapterTest {

    @Mock
    SpringDataCoverLetterReviewRepository reviewRepository;

    @Mock
    SpringDataCoverLetterAtsEvaluationRepository atsRepository;

    @Mock
    SpringDataCoverLetterOptimizationRepository optimizationRepository;

    @Mock
    SpringDataCoverLetterAiAuditRepository auditRepository;

    @Mock
    CoverLetterIdempotencyPort idempotencyPort;

    @InjectMocks
    CoverLetterRetentionRepositoryAdapter adapter;

    @Test
    void purgeMethodsDelegateToRepositories() {
        UUID tenantId = UUID.randomUUID();
        Instant cutoff = Instant.parse("2020-01-01T00:00:00Z");
        when(reviewRepository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff)).thenReturn(2);
        when(atsRepository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff)).thenReturn(3);
        when(optimizationRepository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff)).thenReturn(4);
        when(auditRepository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff)).thenReturn(5);
        when(idempotencyPort.deleteOlderThan(tenantId, cutoff)).thenReturn(6);

        assertEquals(2, adapter.purgeReviewsOlderThan(tenantId, cutoff));
        assertEquals(3, adapter.purgeAtsEvaluationsOlderThan(tenantId, cutoff));
        assertEquals(4, adapter.purgeOptimizationsOlderThan(tenantId, cutoff));
        assertEquals(5, adapter.purgeAiAuditsOlderThan(tenantId, cutoff));
        assertEquals(6, adapter.purgeIdempotencyKeysOlderThan(tenantId, cutoff));

        verify(reviewRepository).deleteByTenantIdAndCreatedAtBefore(eq(tenantId), eq(cutoff));
        verify(idempotencyPort).deleteOlderThan(eq(tenantId), eq(cutoff));
    }
}
