package com.aijobhunter.matching.web.dto;

import com.aijobhunter.matching.domain.MatchStatus;
import java.util.List;
import java.util.UUID;

/**
 * HTTP transport DTOs for matching (driving adapter only).
 */
public final class MatchDtos {

    private MatchDtos() {
    }

    public record RunMatchesRequest(Double minScore, Boolean includeLlmExplanation) {
    }

    public record RunMatchesResponse(int matchCount, List<MatchResponse> matches) {
    }

    public record UpdateMatchStatusRequest(String status) {
    }

    public record MatchResponse(
            UUID id,
            UUID profileId,
            UUID jobId,
            double score,
            String explanation,
            String scoreBreakdown,
            MatchStatus status,
            String jobTitle,
            String company,
            String location,
            Boolean remoteAllowed
    ) {
    }
}
