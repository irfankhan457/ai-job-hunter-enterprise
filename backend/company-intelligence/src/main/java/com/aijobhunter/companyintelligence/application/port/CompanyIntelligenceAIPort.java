package com.aijobhunter.companyintelligence.application.port;

import com.aijobhunter.companyintelligence.domain.model.CompanyProfile;
import java.util.Optional;

/**
 * Outbound port for company AI enrichment. Implemented only via ai-platform adapter.
 */
public interface CompanyIntelligenceAIPort {

    record InsightsResult(
            Optional<String> summary,
            Optional<String> riskAssessment,
            Optional<String> hiringInsights,
            Double confidence,
            String providerId,
            String promptName,
            String promptVersion,
            String requestId,
            Integer tokensUsed,
            String auditDetail) {
    }

    InsightsResult generateInsights(CompanyProfile company, String contextJson);
}
