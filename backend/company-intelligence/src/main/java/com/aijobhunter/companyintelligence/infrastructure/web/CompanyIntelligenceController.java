package com.aijobhunter.companyintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.AiInsightsResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CompanyResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CompanySummaryResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CreateCompanyRequest;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CreateNoteRequest;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.LinkApplicationResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.LinkJobResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.NoteResponse;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.UpdateCompanyRequest;
import com.aijobhunter.companyintelligence.application.service.CompanyIntelligenceApplicationService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/company-intelligence")
@Tag(name = "Company Intelligence", description = "Company profiles, AI insights, watchlist, job/application links")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class CompanyIntelligenceController {

    private final CompanyIntelligenceApplicationService service;

    public CompanyIntelligenceController(CompanyIntelligenceApplicationService service) {
        this.service = service;
    }

    @PostMapping("/companies")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create company profile")
    @ApiResponse(
            responseCode = "201",
            description = "Created",
            content = @Content(schema = @Schema(implementation = CompanyResponse.class)))
    public CompanyResponse create(@Valid @RequestBody CreateCompanyRequest request) {
        return service.create(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/companies")
    @Operation(summary = "List or search my company profiles")
    public List<CompanySummaryResponse> list(@RequestParam(required = false) String q) {
        return service.list(SecurityUtils.requirePrincipal(), q);
    }

    @GetMapping("/companies/{companyId}")
    @Operation(summary = "Get company profile")
    public CompanyResponse get(@PathVariable UUID companyId) {
        return service.get(SecurityUtils.requirePrincipal(), companyId);
    }

    @PutMapping("/companies/{companyId}")
    @Operation(summary = "Update company profile")
    public CompanyResponse update(
            @PathVariable UUID companyId, @Valid @RequestBody UpdateCompanyRequest request) {
        return service.update(SecurityUtils.requirePrincipal(), companyId, request);
    }

    @DeleteMapping("/companies/{companyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete company profile")
    public void delete(@PathVariable UUID companyId) {
        service.delete(SecurityUtils.requirePrincipal(), companyId);
    }

    @PostMapping("/companies/{companyId}/insights")
    @Operation(summary = "Generate AI company summary, risk assessment, and hiring insights")
    public AiInsightsResponse generateInsights(@PathVariable UUID companyId) {
        return service.generateInsights(SecurityUtils.requirePrincipal(), companyId);
    }

    @GetMapping("/companies/{companyId}/insights")
    @Operation(summary = "Get stored AI insights")
    public AiInsightsResponse getInsights(@PathVariable UUID companyId) {
        return service.getInsights(SecurityUtils.requirePrincipal(), companyId);
    }

    @PostMapping("/companies/{companyId}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add company note")
    public NoteResponse addNote(
            @PathVariable UUID companyId, @Valid @RequestBody CreateNoteRequest request) {
        return service.addNote(SecurityUtils.requirePrincipal(), companyId, request);
    }

    @GetMapping("/companies/{companyId}/notes")
    @Operation(summary = "List company notes")
    public List<NoteResponse> listNotes(@PathVariable UUID companyId) {
        return service.listNotes(SecurityUtils.requirePrincipal(), companyId);
    }

    @DeleteMapping("/companies/{companyId}/notes/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete company note")
    public void deleteNote(@PathVariable UUID companyId, @PathVariable UUID noteId) {
        service.deleteNote(SecurityUtils.requirePrincipal(), companyId, noteId);
    }

    @PostMapping("/watchlist/{companyId}")
    @Operation(summary = "Add company to watchlist")
    public CompanyResponse watch(@PathVariable UUID companyId) {
        return service.addToWatchlist(SecurityUtils.requirePrincipal(), companyId);
    }

    @DeleteMapping("/watchlist/{companyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove company from watchlist")
    public void unwatch(@PathVariable UUID companyId) {
        service.removeFromWatchlist(SecurityUtils.requirePrincipal(), companyId);
    }

    @GetMapping("/watchlist")
    @Operation(summary = "List watched companies")
    public List<CompanySummaryResponse> listWatchlist() {
        return service.listWatchlist(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/companies/{companyId}/jobs/{jobId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Link Job Intelligence job to company")
    public LinkJobResponse linkJob(@PathVariable UUID companyId, @PathVariable UUID jobId) {
        return service.linkJob(SecurityUtils.requirePrincipal(), companyId, jobId);
    }

    @DeleteMapping("/companies/{companyId}/jobs/{jobId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Unlink job from company")
    public void unlinkJob(@PathVariable UUID companyId, @PathVariable UUID jobId) {
        service.unlinkJob(SecurityUtils.requirePrincipal(), companyId, jobId);
    }

    @GetMapping("/companies/{companyId}/jobs")
    @Operation(summary = "List linked jobs")
    public List<LinkJobResponse> listJobs(@PathVariable UUID companyId) {
        return service.listJobLinks(SecurityUtils.requirePrincipal(), companyId);
    }

    @PostMapping("/companies/{companyId}/applications/{applicationId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Link Application Management application to company")
    public LinkApplicationResponse linkApplication(
            @PathVariable UUID companyId, @PathVariable UUID applicationId) {
        return service.linkApplication(SecurityUtils.requirePrincipal(), companyId, applicationId);
    }

    @DeleteMapping("/companies/{companyId}/applications/{applicationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Unlink application from company")
    public void unlinkApplication(@PathVariable UUID companyId, @PathVariable UUID applicationId) {
        service.unlinkApplication(SecurityUtils.requirePrincipal(), companyId, applicationId);
    }

    @GetMapping("/companies/{companyId}/applications")
    @Operation(summary = "List linked applications")
    public List<LinkApplicationResponse> listApplications(@PathVariable UUID companyId) {
        return service.listApplicationLinks(SecurityUtils.requirePrincipal(), companyId);
    }
}
