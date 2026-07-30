package com.aijobhunter.profileintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CreateProfileRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileSummaryResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.UpdateProfileRequest;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

/**
 * Candidate Intelligence Engine REST API.
 * Distinct from legacy {@code /api/v1/profiles}.
 */
@RestController
@RequestMapping(ApiPaths.API_V1 + "/profile")
@Tag(name = "Profile Intelligence", description = "Canonical candidate profile (intelligence engine)")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class ProfileIntelligenceController {

    private final CandidateProfileApplicationService service;

    public ProfileIntelligenceController(CandidateProfileApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a candidate profile")
    @ApiResponses({
        @ApiResponse(
                responseCode = "201",
                description = "Created",
                content = @Content(schema = @Schema(implementation = ProfileResponse.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed"),
        @ApiResponse(responseCode = "409", description = "Profile already exists")
    })
    public ProfileResponse create(@Valid @RequestBody CreateProfileRequest request) {
        return service.create(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a candidate profile by id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Found"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ProfileResponse get(@PathVariable UUID id) {
        return service.get(SecurityUtils.requirePrincipal(), id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a candidate profile (optimistic lock + version snapshot)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Updated"),
        @ApiResponse(responseCode = "404", description = "Not found"),
        @ApiResponse(responseCode = "409", description = "Optimistic lock conflict")
    })
    public ProfileResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateProfileRequest request) {
        return service.update(SecurityUtils.requirePrincipal(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a candidate profile")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Deleted"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public void delete(@PathVariable UUID id) {
        service.delete(SecurityUtils.requirePrincipal(), id);
    }

    @GetMapping("/{id}/summary")
    @Operation(summary = "Get a lightweight profile summary")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Summary"),
        @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ProfileSummaryResponse summary(@PathVariable UUID id) {
        return service.summary(SecurityUtils.requirePrincipal(), id);
    }
}
