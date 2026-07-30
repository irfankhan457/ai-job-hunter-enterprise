package com.aijobhunter.profile.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.profile.service.ProfileService;
import com.aijobhunter.profile.web.dto.ProfileDtos.ExtractSkillsRequest;
import com.aijobhunter.profile.web.dto.ProfileDtos.ExtractSkillsResponse;
import com.aijobhunter.profile.web.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profile.web.dto.ProfileDtos.UpsertProfileRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/profiles")
@Tag(name = "Profiles", description = "Candidate profile management")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get or create the current user's candidate profile")
    @ApiResponse(responseCode = "200", description = "Profile returned")
    public ProfileResponse getMine() {
        return ProfileResponse.from(profileService.getOrCreateMine(SecurityUtils.requirePrincipal()));
    }

    @PutMapping("/me")
    @Operation(summary = "Upsert the current user's candidate profile")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile saved"),
        @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    public ProfileResponse upsertMine(@Valid @RequestBody UpsertProfileRequest request) {
        return ProfileResponse.from(profileService.upsertMine(SecurityUtils.requirePrincipal(), request));
    }

    @PostMapping("/me/extract-skills")
    @Operation(summary = "Extract skills from free text using Spring AI")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Skills extracted (or keyword fallback)"),
        @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    public ExtractSkillsResponse extractSkills(@Valid @RequestBody ExtractSkillsRequest request) {
        return new ExtractSkillsResponse(profileService.extractSkills(SecurityUtils.requirePrincipal(), request.text()));
    }
}
