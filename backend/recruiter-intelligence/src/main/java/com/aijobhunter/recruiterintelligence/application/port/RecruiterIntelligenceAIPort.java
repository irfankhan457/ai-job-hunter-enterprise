package com.aijobhunter.recruiterintelligence.application.port;

import com.aijobhunter.recruiterintelligence.domain.model.RecruiterContact;
import java.util.Optional;

public interface RecruiterIntelligenceAIPort {

    record InsightsResult(
            Optional<String> summary,
            Optional<String> communicationInsights,
            Double confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String auditDetail) {
    }

    InsightsResult generateInsights(RecruiterContact recruiter, String contextJson);
}
