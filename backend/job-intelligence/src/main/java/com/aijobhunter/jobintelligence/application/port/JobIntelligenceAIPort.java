package com.aijobhunter.jobintelligence.application.port;

import com.aijobhunter.jobintelligence.domain.model.NormalizedJob;
import java.util.Optional;

public interface JobIntelligenceAIPort {

    ClassificationResult classify(NormalizedJob job);

    Optional<String> explainMatch(String profileSummary, String jobSummary, String deterministicExplanation);

    record ClassificationResult(
            String notes,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            int tokensUsed,
            String auditDetail) {
    }
}
