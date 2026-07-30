package com.aijobhunter.candidateintelligence.application.port;

import com.aijobhunter.candidateintelligence.domain.model.CandidateIntelligenceReport;
import java.util.Optional;
import java.util.UUID;

/**
 * AI enrichment exclusively through ai-platform.
 */
public interface IntelligenceAIPort {

    Enrichment enrich(CandidateIntelligenceReport deterministicReport, String profileSnapshotJson);

    record Enrichment(
            Optional<String> summary,
            Optional<String> explanation,
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            int tokensUsed,
            String auditDetail) {
    }
}
