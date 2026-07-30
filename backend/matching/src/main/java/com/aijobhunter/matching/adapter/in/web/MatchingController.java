package com.aijobhunter.matching.adapter.in.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.MatchView;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.RunCommand;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.RunResult;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.UpdateStatusCommand;
import com.aijobhunter.matching.domain.port.in.MatchingUseCases;
import com.aijobhunter.matching.web.dto.MatchDtos.MatchResponse;
import com.aijobhunter.matching.web.dto.MatchDtos.RunMatchesRequest;
import com.aijobhunter.matching.web.dto.MatchDtos.RunMatchesResponse;
import com.aijobhunter.matching.web.dto.MatchDtos.UpdateMatchStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Driving adapter for matching HTTP API.
 */
@RestController
@RequestMapping(ApiPaths.API_V1 + "/matches")
@Tag(name = "Matching", description = "Job-to-profile scoring")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class MatchingController {

    private final MatchingUseCases matchingUseCases;

    public MatchingController(MatchingUseCases matchingUseCases) {
        this.matchingUseCases = matchingUseCases;
    }

    @PostMapping("/run")
    @Operation(summary = "Recompute matches for the current user's profile")
    @ApiResponse(responseCode = "200", description = "Matches computed")
    public RunMatchesResponse run(@RequestBody(required = false) RunMatchesRequest request) {
        RunCommand command = request == null
                ? new RunCommand(null, null)
                : new RunCommand(request.minScore(), request.includeLlmExplanation());
        RunResult result = matchingUseCases.run(SecurityUtils.requirePrincipal(), command);
        return new RunMatchesResponse(
                result.matchCount(), result.matches().stream().map(MatchingController::toResponse).toList());
    }

    @GetMapping
    @Operation(summary = "List matches for the current profile, highest score first")
    public List<MatchResponse> list() {
        return matchingUseCases.list(SecurityUtils.requirePrincipal()).stream()
                .map(MatchingController::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single match by id")
    public MatchResponse get(@PathVariable UUID id) {
        return toResponse(matchingUseCases.get(SecurityUtils.requirePrincipal(), id));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update match status (NEW, VIEWED, DISMISSED, SAVED)")
    public MatchResponse updateStatus(@PathVariable UUID id, @Valid @RequestBody UpdateMatchStatusRequest request) {
        return toResponse(matchingUseCases.updateStatus(
                SecurityUtils.requirePrincipal(), id, new UpdateStatusCommand(request.status())));
    }

    private static MatchResponse toResponse(MatchView view) {
        return new MatchResponse(
                view.id(),
                view.profileId(),
                view.jobId(),
                view.score(),
                view.explanation(),
                view.scoreBreakdown(),
                view.status(),
                view.jobTitle(),
                view.company(),
                view.location(),
                view.remoteAllowed());
    }
}
