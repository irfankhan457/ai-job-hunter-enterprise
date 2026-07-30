package com.aijobhunter.profileintelligence.application.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CreateProfileRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileSummaryResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.UpdateProfileRequest;
import com.aijobhunter.profileintelligence.application.mapper.ProfileMapper;
import com.aijobhunter.profileintelligence.application.port.CandidateProfileRepositoryPort;
import com.aijobhunter.profileintelligence.domain.model.CandidateProfile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateProfileApplicationService {

    private final CandidateProfileRepositoryPort repository;
    private final ProfileMapper mapper;
    private final ObjectMapper objectMapper;

    public CandidateProfileApplicationService(
            CandidateProfileRepositoryPort repository, ProfileMapper mapper, ObjectMapper objectMapper) {
        this.repository = repository;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ProfileResponse create(UserPrincipal principal, CreateProfileRequest request) {
        if (repository.existsByUserAndTenant(principal.getUserId(), principal.getTenantId())) {
            throw ApiException.conflict("A profile already exists for this user in the tenant");
        }
        CandidateProfile profile = new CandidateProfile(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), request.displayName().trim());
        mapper.applyCreate(profile, request);
        try {
            CandidateProfile saved = repository.save(profile);
            return mapper.toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw ApiException.conflict("A profile already exists for this user in the tenant");
        }
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(UserPrincipal principal, UUID id) {
        return mapper.toResponse(requireProfile(principal, id));
    }

    @Transactional(readOnly = true)
    public ProfileSummaryResponse summary(UserPrincipal principal, UUID id) {
        return mapper.toSummary(requireProfile(principal, id));
    }

    @Transactional
    public ProfileResponse update(UserPrincipal principal, UUID id, UpdateProfileRequest request) {
        CandidateProfile profile = requireProfile(principal, id);
        if (request.expectedRowVersion() != null && request.expectedRowVersion() != profile.getRowVersion()) {
            throw ApiException.conflict(
                    "Profile was modified concurrently (expected rowVersion="
                            + request.expectedRowVersion()
                            + ", actual="
                            + profile.getRowVersion()
                            + ")");
        }
        try {
            String snapshot = snapshotJson(profile);
            profile.recordVersionSnapshot(snapshot, "profile.update", principal.getUserId());
            mapper.applyUpdate(profile, request);
            CandidateProfile saved = repository.save(profile);
            return mapper.toResponse(saved);
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw ApiException.conflict("Profile was modified concurrently; refresh and retry");
        }
    }

    @Transactional
    public void delete(UserPrincipal principal, UUID id) {
        CandidateProfile profile = requireProfile(principal, id);
        profile.softDelete();
        repository.save(profile);
    }

    private CandidateProfile requireProfile(UserPrincipal principal, UUID id) {
        CandidateProfile profile = repository
                .findByIdAndTenant(id, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Profile not found: " + id));
        // Candidates may only access their own profile; admins/recruiters in tenant may read all.
        if (isCandidateOnly(principal) && !profile.getUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's profile");
        }
        return profile;
    }

    private static boolean isCandidateOnly(UserPrincipal principal) {
        var roles = principal.getRoles();
        boolean elevated = roles.contains("ORG_OWNER")
                || roles.contains("ORG_ADMIN")
                || roles.contains("RECRUITER")
                || roles.contains("PLATFORM_ADMIN");
        return !elevated;
    }

    private String snapshotJson(CandidateProfile profile) {
        try {
            return objectMapper.writeValueAsString(mapper.toResponse(profile));
        } catch (JsonProcessingException e) {
            return "{\"profileId\":\"" + profile.getId() + "\",\"version\":" + profile.getProfileVersion() + "}";
        }
    }
}
