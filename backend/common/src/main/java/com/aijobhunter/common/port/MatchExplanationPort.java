package com.aijobhunter.common.port;

import java.util.UUID;

/**
 * Outbound port for optional LLM match explanations.
 * Implemented by the ai module; consumed by matching without depending on ai types.
 */
public interface MatchExplanationPort {

    /**
     * @return natural-language explanation, or empty optional semantics via null/blank on failure
     */
    String explainMatch(UUID tenantId, String profileSummary, String jobSummary, double score);
}
