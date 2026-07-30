package com.aijobhunter.matching.domain.port.in;

import com.aijobhunter.matching.domain.MatchStatus;
import java.util.List;
import java.util.UUID;

public final class MatchingCommands {

    private MatchingCommands() {
    }

    public record RunCommand(Double minScore, Boolean includeLlmExplanation) {
    }

    public record UpdateStatusCommand(String status) {
    }

    public record MatchView(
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

    public record RunResult(int matchCount, List<MatchView> matches) {
    }
}
