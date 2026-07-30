package com.aijobhunter.ai.infrastructure;

import com.aijobhunter.ai.service.DocumentGenerationService;
import com.aijobhunter.common.port.MatchExplanationPort;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class MatchExplanationPortAdapter implements MatchExplanationPort {

    private final DocumentGenerationService documentGenerationService;

    public MatchExplanationPortAdapter(DocumentGenerationService documentGenerationService) {
        this.documentGenerationService = documentGenerationService;
    }

    @Override
    public String explainMatch(UUID tenantId, String profileSummary, String jobSummary, double score) {
        return documentGenerationService.explainMatch(tenantId, profileSummary, jobSummary, score);
    }
}
