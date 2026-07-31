package com.aijobhunter.interviewintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CatalogMetadataResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.CreatePrepRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.EnrichQuestionsRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.EnrichmentBatchResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.GenerateModelAnswersRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.GenerateQuestionsRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.GeneratedQuestionSetResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ModelAnswerBatchResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ModelAnswerResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PracticeEvaluationResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.QuestionEnrichmentResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SubmitPracticeRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PrepWorkspaceResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PrepWorkspaceSummaryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PreviewQuestionsRequest;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.PreviewQuestionSetResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ProgressSummaryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.QuestionResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ReadinessStatusResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.UpdatePrepMetadataRequest;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceApplicationService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/interview-intelligence")
@Tag(
        name = "Interview Intelligence",
        description =
                "Interview prep workspaces, deterministic questions, AI enrichment, model answers, and practice critique")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class InterviewIntelligenceController {

    private final InterviewIntelligenceApplicationService service;

    public InterviewIntelligenceController(InterviewIntelligenceApplicationService service) {
        this.service = service;
    }

    @PostMapping("/prep")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an interview preparation workspace")
    @ApiResponse(
            responseCode = "201",
            description = "Workspace created",
            content = @Content(schema = @Schema(implementation = PrepWorkspaceResponse.class)))
    @ApiResponse(responseCode = "409", description = "Active workspace already exists for profile+job")
    public PrepWorkspaceResponse createPrep(@Valid @RequestBody CreatePrepRequest request) {
        return service.createPrep(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/prep/{prepId}")
    @Operation(summary = "Get interview prep workspace by id")
    public PrepWorkspaceResponse getPrep(@PathVariable UUID prepId) {
        return service.getPrep(SecurityUtils.requirePrincipal(), prepId);
    }

    @PutMapping("/prep/{prepId}/metadata")
    @Operation(summary = "Update company context and interview metadata")
    public PrepWorkspaceResponse updateMetadata(
            @PathVariable UUID prepId, @Valid @RequestBody UpdatePrepMetadataRequest request) {
        return service.updateMetadata(SecurityUtils.requirePrincipal(), prepId, request);
    }

    @GetMapping("/prep")
    @Operation(
            summary = "List my interview prep workspaces",
            description = "Owner-scoped list. Optional page/size caps result size (default size=50, max=100).")
    public List<PrepWorkspaceSummaryResponse> listPrep(
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer page,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer size) {
        List<PrepWorkspaceSummaryResponse> all = service.listPrep(SecurityUtils.requirePrincipal());
        return pageSlice(all, page, size);
    }

    @DeleteMapping("/prep/{prepId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete (archive) a prep workspace")
    public void deletePrep(@PathVariable UUID prepId) {
        service.deletePrep(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/prep/{prepId}/progress")
    @Operation(summary = "Progress summary for a prep workspace")
    public ProgressSummaryResponse progress(@PathVariable UUID prepId) {
        return service.progress(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/prep/{prepId}/readiness")
    @Operation(summary = "Stored readiness status (score fields only; scoring algorithm in a later phase)")
    public ReadinessStatusResponse readiness(@PathVariable UUID prepId) {
        return service.readiness(SecurityUtils.requirePrincipal(), prepId);
    }

    @PostMapping("/questions/generate/{prepId}")
    @Operation(summary = "Generate deterministic interview questions for a prep workspace (no AI)")
    @ApiResponse(
            responseCode = "200",
            description = "Generated question set",
            content = @Content(schema = @Schema(implementation = GeneratedQuestionSetResponse.class)))
    public GeneratedQuestionSetResponse generateQuestions(
            @PathVariable UUID prepId, @RequestBody(required = false) GenerateQuestionsRequest request) {
        return service.generateQuestions(SecurityUtils.requirePrincipal(), prepId, request);
    }

    @PostMapping("/questions/preview")
    @Operation(summary = "Preview deterministic questions without persisting")
    public PreviewQuestionSetResponse previewQuestions(@Valid @RequestBody PreviewQuestionsRequest request) {
        return service.previewQuestions(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/questions/prep/{prepId}")
    @Operation(summary = "List stored questions for a prep workspace")
    public List<QuestionResponse> listQuestions(@PathVariable UUID prepId) {
        return service.listQuestions(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/questions/categories")
    @Operation(summary = "List catalog categories")
    public List<String> listCategories() {
        return service.catalogMetadata().categories();
    }

    @GetMapping("/questions/technologies")
    @Operation(summary = "List catalog technologies")
    public List<String> listTechnologies() {
        return service.catalogMetadata().technologies();
    }

    @GetMapping("/questions/difficulties")
    @Operation(summary = "List difficulty levels")
    public List<String> listDifficulties() {
        return service.catalogMetadata().difficulties();
    }

    @GetMapping("/questions/catalog")
    @Operation(summary = "Catalog metadata (categories, technologies, difficulties, experience levels)")
    public CatalogMetadataResponse catalog() {
        return service.catalogMetadata();
    }

    @PostMapping("/questions/enrich/{prepId}")
    @Operation(summary = "AI-enrich deterministic questions (original body preserved)")
    @ApiResponse(
            responseCode = "200",
            description = "Enrichment batch result",
            content = @Content(schema = @Schema(implementation = EnrichmentBatchResponse.class)))
    public EnrichmentBatchResponse enrichQuestions(
            @PathVariable UUID prepId, @RequestBody(required = false) EnrichQuestionsRequest request) {
        return service.enrichQuestions(SecurityUtils.requirePrincipal(), prepId, request);
    }

    @PostMapping("/questions/re-enrich/{prepId}")
    @Operation(summary = "Force re-enrichment of deterministic questions")
    public EnrichmentBatchResponse reEnrichQuestions(
            @PathVariable UUID prepId, @RequestBody(required = false) EnrichQuestionsRequest request) {
        return service.reEnrichQuestions(SecurityUtils.requirePrincipal(), prepId, request);
    }

    @GetMapping("/questions/enriched/{prepId}")
    @Operation(summary = "List AI enrichments for a prep workspace")
    public List<QuestionEnrichmentResponse> listEnrichments(@PathVariable UUID prepId) {
        return service.listEnrichments(SecurityUtils.requirePrincipal(), prepId);
    }

    @PostMapping("/model-answers/generate/{prepId}")
    @Operation(summary = "Generate AI model answers for top-K deterministic questions")
    @ApiResponse(
            responseCode = "200",
            description = "Model answer batch result",
            content = @Content(schema = @Schema(implementation = ModelAnswerBatchResponse.class)))
    public ModelAnswerBatchResponse generateModelAnswers(
            @PathVariable UUID prepId, @RequestBody(required = false) GenerateModelAnswersRequest request) {
        return service.generateModelAnswers(SecurityUtils.requirePrincipal(), prepId, request);
    }

    @PostMapping("/model-answers/regenerate/{prepId}")
    @Operation(summary = "Force regenerate AI model answers (top-K)")
    public ModelAnswerBatchResponse regenerateModelAnswers(
            @PathVariable UUID prepId, @RequestBody(required = false) GenerateModelAnswersRequest request) {
        return service.regenerateModelAnswers(SecurityUtils.requirePrincipal(), prepId, request);
    }

    @PostMapping("/model-answers/generate/{prepId}/{questionId}")
    @Operation(summary = "Generate or refresh a model answer for one question")
    public ModelAnswerResponse generateModelAnswerForQuestion(
            @PathVariable UUID prepId,
            @PathVariable UUID questionId,
            @RequestBody(required = false) GenerateModelAnswersRequest request) {
        return service.generateModelAnswerForQuestion(
                SecurityUtils.requirePrincipal(), prepId, questionId, request);
    }

    @GetMapping("/model-answers/{prepId}")
    @Operation(summary = "List stored model answers for a prep workspace")
    public List<ModelAnswerResponse> listModelAnswers(@PathVariable UUID prepId) {
        return service.listModelAnswers(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/model-answers/{prepId}/{questionId}")
    @Operation(summary = "Get stored model answer for a question")
    public ModelAnswerResponse getModelAnswer(@PathVariable UUID prepId, @PathVariable UUID questionId) {
        return service.getModelAnswer(SecurityUtils.requirePrincipal(), prepId, questionId);
    }

    @PostMapping("/practice/submit/{prepId}/{questionId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Submit a practice answer (optionally evaluate immediately)")
    @ApiResponse(
            responseCode = "201",
            description = "Practice answer stored (and evaluated if requested)",
            content = @Content(schema = @Schema(implementation = PracticeEvaluationResponse.class)))
    public PracticeEvaluationResponse submitPractice(
            @PathVariable UUID prepId,
            @PathVariable UUID questionId,
            @Valid @RequestBody SubmitPracticeRequest request) {
        return service.submitPracticeAnswer(SecurityUtils.requirePrincipal(), prepId, questionId, request);
    }

    @PostMapping("/practice/evaluate/{prepId}/{practiceId}")
    @Operation(summary = "Evaluate a stored practice answer (no-op if already evaluated)")
    public PracticeEvaluationResponse evaluatePractice(
            @PathVariable UUID prepId, @PathVariable UUID practiceId) {
        return service.evaluatePracticeAnswer(SecurityUtils.requirePrincipal(), prepId, practiceId);
    }

    @PostMapping("/practice/re-evaluate/{prepId}/{practiceId}")
    @Operation(summary = "Force re-evaluate a practice answer")
    public PracticeEvaluationResponse reEvaluatePractice(
            @PathVariable UUID prepId, @PathVariable UUID practiceId) {
        return service.reEvaluatePracticeAnswer(SecurityUtils.requirePrincipal(), prepId, practiceId);
    }

    @GetMapping("/practice/{prepId}")
    @Operation(summary = "List practice evaluations for a prep workspace")
    public List<PracticeEvaluationResponse> listPracticeEvaluations(@PathVariable UUID prepId) {
        return service.listPracticeEvaluations(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/practice/history/{prepId}/{questionId}")
    @Operation(summary = "Practice evaluation history for a question")
    public List<PracticeEvaluationResponse> practiceHistory(
            @PathVariable UUID prepId, @PathVariable UUID questionId) {
        return service.listPracticeHistory(SecurityUtils.requirePrincipal(), prepId, questionId);
    }

    @GetMapping("/practice/answer/{prepId}/{practiceId}")
    @Operation(summary = "Get a single practice evaluation")
    public PracticeEvaluationResponse getPracticeEvaluation(
            @PathVariable UUID prepId, @PathVariable UUID practiceId) {
        return service.getPracticeEvaluation(SecurityUtils.requirePrincipal(), prepId, practiceId);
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
