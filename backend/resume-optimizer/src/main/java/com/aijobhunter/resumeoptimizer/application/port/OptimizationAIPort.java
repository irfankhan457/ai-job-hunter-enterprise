package com.aijobhunter.resumeoptimizer.application.port;

import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationReport;
import java.util.Optional;

/**
 * AI enrichment exclusively through ai-platform (AIChatGateway + versioned prompts).
 */
public interface OptimizationAIPort {

    Enrichment enrich(ResumeOptimizationReport report, String profileSnapshotJson, String jobSummary);

    record Enrichment(
            Optional<String> enhancedSummary,
            Optional<String> explanation,
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            int tokensUsed,
            String auditDetail) {
    }
}
