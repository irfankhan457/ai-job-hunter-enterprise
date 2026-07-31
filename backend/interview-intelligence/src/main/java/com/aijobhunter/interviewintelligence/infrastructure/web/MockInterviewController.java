package com.aijobhunter.interviewintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CreateMockSessionRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.MockQuestionItemDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.MockSessionResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.MockSessionSummaryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SubmitMockAnswerRequest;
import com.aijobhunter.interviewintelligence.application.service.MockInterviewApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/interview-intelligence/mock")
@Tag(name = "Interview Intelligence Mock", description = "Mock interview session orchestration")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class MockInterviewController {

    private final MockInterviewApplicationService service;

    public MockInterviewController(MockInterviewApplicationService service) {
        this.service = service;
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a mock interview session (READY after question selection)")
    @ApiResponse(
            responseCode = "201",
            content = @Content(schema = @Schema(implementation = MockSessionResponse.class)))
    public MockSessionResponse create(@Valid @RequestBody CreateMockSessionRequest request) {
        return service.createSession(SecurityUtils.requirePrincipal(), request);
    }

    @PostMapping("/sessions/{sessionId}/start")
    @Operation(summary = "Start a READY mock session")
    public MockSessionResponse start(@PathVariable UUID sessionId) {
        return service.startSession(SecurityUtils.requirePrincipal(), sessionId);
    }

    @GetMapping("/sessions/{sessionId}/next")
    @Operation(summary = "Get next unanswered question")
    public MockQuestionItemDto next(@PathVariable UUID sessionId) {
        return service.nextQuestion(SecurityUtils.requirePrincipal(), sessionId);
    }

    @PostMapping("/sessions/{sessionId}/answers")
    @Operation(summary = "Submit answer for a mock item (reuses practice critique)")
    public MockSessionResponse submit(
            @PathVariable UUID sessionId, @Valid @RequestBody SubmitMockAnswerRequest request) {
        return service.submitAnswer(SecurityUtils.requirePrincipal(), sessionId, request);
    }

    @PostMapping("/sessions/{sessionId}/pause")
    @Operation(summary = "Pause an in-progress mock session")
    public MockSessionResponse pause(@PathVariable UUID sessionId) {
        return service.pause(SecurityUtils.requirePrincipal(), sessionId);
    }

    @PostMapping("/sessions/{sessionId}/resume")
    @Operation(summary = "Resume a paused mock session")
    public MockSessionResponse resume(@PathVariable UUID sessionId) {
        return service.resume(SecurityUtils.requirePrincipal(), sessionId);
    }

    @PostMapping("/sessions/{sessionId}/complete")
    @Operation(summary = "Complete mock session and build summary")
    public MockSessionResponse complete(@PathVariable UUID sessionId) {
        return service.complete(SecurityUtils.requirePrincipal(), sessionId);
    }

    @PostMapping("/sessions/{sessionId}/cancel")
    @Operation(summary = "Cancel mock session")
    public MockSessionResponse cancel(@PathVariable UUID sessionId) {
        return service.cancel(SecurityUtils.requirePrincipal(), sessionId);
    }

    @GetMapping("/sessions/{sessionId}")
    @Operation(summary = "Get mock session state")
    public MockSessionResponse get(@PathVariable UUID sessionId) {
        return service.getSession(SecurityUtils.requirePrincipal(), sessionId);
    }

    @GetMapping("/sessions/{sessionId}/summary")
    @Operation(summary = "Get mock session summary")
    public MockSessionSummaryResponse summary(@PathVariable UUID sessionId) {
        return service.sessionSummary(SecurityUtils.requirePrincipal(), sessionId);
    }

    @GetMapping("/history/prep/{prepId}")
    @Operation(summary = "Mock session history for a prep workspace")
    public List<MockSessionResponse> historyByPrep(@PathVariable UUID prepId) {
        return service.historyByPrep(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/history")
    @Operation(
            summary = "My mock session history",
            description = "Optional page/size (default size=50, max=100).")
    public List<MockSessionResponse> historyMine(
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer page,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer size) {
        List<MockSessionResponse> all = service.historyMine(SecurityUtils.requirePrincipal());
        return pageSlice(all, page, size);
    }

    private static <T> List<T> pageSlice(List<T> all, Integer page, Integer size) {
        if (all == null || all.isEmpty()) {
            return List.of();
        }
        int p = page == null || page < 0 ? 0 : page;
        int s = size == null ? 50 : Math.max(1, Math.min(100, size));
        int from = Math.min(all.size(), p * s);
        int to = Math.min(all.size(), from + s);
        return all.subList(from, to);
    }
}
