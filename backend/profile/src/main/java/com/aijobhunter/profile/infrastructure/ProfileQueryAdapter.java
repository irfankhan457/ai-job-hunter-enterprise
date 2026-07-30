package com.aijobhunter.profile.infrastructure;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.ProfileQueryPort;
import com.aijobhunter.profile.domain.CandidateProfile;
import com.aijobhunter.profile.domain.ProfileSkill;
import com.aijobhunter.profile.repo.CandidateProfileRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ProfileQueryAdapter implements ProfileQueryPort {

    private final CandidateProfileRepository profileRepository;

    public ProfileQueryAdapter(CandidateProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileSnapshot requireMine(UUID tenantId, UUID userId) {
        CandidateProfile profile = profileRepository
                .findByUserIdAndTenantIdAndDeletedAtIsNull(userId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Profile not found. Create your profile first."));
        return toSnapshot(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileSnapshot requireById(UUID tenantId, UUID profileId) {
        CandidateProfile profile = profileRepository
                .findByIdAndTenantIdAndDeletedAtIsNull(profileId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Profile not found"));
        return toSnapshot(profile);
    }

    private static ProfileSnapshot toSnapshot(CandidateProfile profile) {
        return new ProfileSnapshot(
                profile.getId(),
                profile.getTenantId(),
                profile.getUserId(),
                profile.getHeadline(),
                profile.getSummary(),
                profile.getLocation(),
                profile.getRemotePreference() == null ? null : profile.getRemotePreference().name(),
                profile.getSeniority() == null ? null : profile.getSeniority().name(),
                profile.getDesiredSalaryMin(),
                profile.getDesiredSalaryMax(),
                profile.getSalaryCurrency(),
                profile.getResumeText(),
                profile.getSkills().stream().map(ProfileSkill::getName).toList());
    }
}
