package com.aijobhunter.recruiterintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.AiInsightsResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.AnalyticsResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CommunicationResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateCommunicationRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateFollowUpRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateNoteRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateRecruiterRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.FollowUpResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.LinkApplicationResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.NoteResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.RecruiterResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.RecruiterSummaryResponse;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.UpdateFollowUpRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.UpdateRecruiterRequest;
import com.aijobhunter.recruiterintelligence.application.service.RecruiterIntelligenceApplicationService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping(ApiPaths.API_V1 + "/recruiter-intelligence")
@Tag(name = "Recruiter Intelligence", description = "Recruiter CRM: contacts, timeline, follow-ups, AI insights")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class RecruiterIntelligenceController {

    private final RecruiterIntelligenceApplicationService service;

    public RecruiterIntelligenceController(RecruiterIntelligenceApplicationService service) {
        this.service = service;
    }

    @PostMapping("/recruiters")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create recruiter contact")
    public RecruiterResponse create(@Valid @RequestBody CreateRecruiterRequest request) {
        return service.create(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/recruiters")
    @Operation(summary = "List or search my recruiters")
    public List<RecruiterSummaryResponse> list(@RequestParam(required = false) String q) {
        return service.list(SecurityUtils.requirePrincipal(), q);
    }

    @GetMapping("/recruiters/{recruiterId}")
    @Operation(summary = "Get recruiter profile")
    public RecruiterResponse get(@PathVariable UUID recruiterId) {
        return service.get(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @PutMapping("/recruiters/{recruiterId}")
    @Operation(summary = "Update recruiter profile")
    public RecruiterResponse update(
            @PathVariable UUID recruiterId, @Valid @RequestBody UpdateRecruiterRequest request) {
        return service.update(SecurityUtils.requirePrincipal(), recruiterId, request);
    }

    @DeleteMapping("/recruiters/{recruiterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete recruiter")
    public void delete(@PathVariable UUID recruiterId) {
        service.delete(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @PostMapping("/recruiters/{recruiterId}/companies/{companyId}")
    @Operation(summary = "Associate Company Intelligence company")
    public RecruiterResponse associateCompany(
            @PathVariable UUID recruiterId, @PathVariable UUID companyId) {
        return service.associateCompany(SecurityUtils.requirePrincipal(), recruiterId, companyId);
    }

    @PostMapping("/recruiters/{recruiterId}/insights")
    @Operation(summary = "Generate AI recruiter summary and communication insights")
    public AiInsightsResponse generateInsights(@PathVariable UUID recruiterId) {
        return service.generateInsights(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @GetMapping("/recruiters/{recruiterId}/insights")
    @Operation(summary = "Get stored AI insights")
    public AiInsightsResponse getInsights(@PathVariable UUID recruiterId) {
        return service.getInsights(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @PostMapping("/recruiters/{recruiterId}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add recruiter note")
    public NoteResponse addNote(
            @PathVariable UUID recruiterId, @Valid @RequestBody CreateNoteRequest request) {
        return service.addNote(SecurityUtils.requirePrincipal(), recruiterId, request);
    }

    @GetMapping("/recruiters/{recruiterId}/notes")
    @Operation(summary = "List recruiter notes")
    public List<NoteResponse> listNotes(@PathVariable UUID recruiterId) {
        return service.listNotes(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @DeleteMapping("/recruiters/{recruiterId}/notes/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete note")
    public void deleteNote(@PathVariable UUID recruiterId, @PathVariable UUID noteId) {
        service.deleteNote(SecurityUtils.requirePrincipal(), recruiterId, noteId);
    }

    @PostMapping("/recruiters/{recruiterId}/communications")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Log communication timeline event")
    public CommunicationResponse addCommunication(
            @PathVariable UUID recruiterId, @Valid @RequestBody CreateCommunicationRequest request) {
        return service.addCommunication(SecurityUtils.requirePrincipal(), recruiterId, request);
    }

    @GetMapping("/recruiters/{recruiterId}/communications")
    @Operation(summary = "List communication timeline")
    public List<CommunicationResponse> listCommunications(@PathVariable UUID recruiterId) {
        return service.listCommunications(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @PostMapping("/recruiters/{recruiterId}/follow-ups")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Schedule follow-up")
    public FollowUpResponse scheduleFollowUp(
            @PathVariable UUID recruiterId, @Valid @RequestBody CreateFollowUpRequest request) {
        return service.scheduleFollowUp(SecurityUtils.requirePrincipal(), recruiterId, request);
    }

    @PutMapping("/recruiters/{recruiterId}/follow-ups/{followUpId}")
    @Operation(summary = "Update / complete / cancel follow-up")
    public FollowUpResponse updateFollowUp(
            @PathVariable UUID recruiterId,
            @PathVariable UUID followUpId,
            @Valid @RequestBody UpdateFollowUpRequest request) {
        return service.updateFollowUp(SecurityUtils.requirePrincipal(), recruiterId, followUpId, request);
    }

    @GetMapping("/recruiters/{recruiterId}/follow-ups")
    @Operation(summary = "List follow-ups for recruiter")
    public List<FollowUpResponse> listFollowUps(@PathVariable UUID recruiterId) {
        return service.listFollowUps(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @GetMapping("/follow-ups")
    @Operation(summary = "List my open follow-ups")
    public List<FollowUpResponse> listMyOpenFollowUps() {
        return service.listMyOpenFollowUps(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/favorites/{recruiterId}")
    @Operation(summary = "Add favorite recruiter")
    public RecruiterResponse favorite(@PathVariable UUID recruiterId) {
        return service.addFavorite(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @DeleteMapping("/favorites/{recruiterId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove favorite")
    public void unfavorite(@PathVariable UUID recruiterId) {
        service.removeFavorite(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @GetMapping("/favorites")
    @Operation(summary = "List favorite recruiters")
    public List<RecruiterSummaryResponse> listFavorites() {
        return service.listFavorites(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/recruiters/{recruiterId}/applications/{applicationId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Link Application Management application")
    public LinkApplicationResponse linkApplication(
            @PathVariable UUID recruiterId, @PathVariable UUID applicationId) {
        return service.linkApplication(SecurityUtils.requirePrincipal(), recruiterId, applicationId);
    }

    @DeleteMapping("/recruiters/{recruiterId}/applications/{applicationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Unlink application")
    public void unlinkApplication(@PathVariable UUID recruiterId, @PathVariable UUID applicationId) {
        service.unlinkApplication(SecurityUtils.requirePrincipal(), recruiterId, applicationId);
    }

    @GetMapping("/recruiters/{recruiterId}/applications")
    @Operation(summary = "List linked applications")
    public List<LinkApplicationResponse> listApplications(@PathVariable UUID recruiterId) {
        return service.listApplicationLinks(SecurityUtils.requirePrincipal(), recruiterId);
    }

    @GetMapping("/analytics")
    @Operation(summary = "Recruiter analytics for current user")
    public AnalyticsResponse analytics() {
        return service.analytics(SecurityUtils.requirePrincipal());
    }
}
