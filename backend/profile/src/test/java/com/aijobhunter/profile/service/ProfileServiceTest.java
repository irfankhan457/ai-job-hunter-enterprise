package com.aijobhunter.profile.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.port.SkillExtractionPort;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profile.domain.CandidateProfile;
import com.aijobhunter.profile.domain.RemotePreference;
import com.aijobhunter.profile.domain.SeniorityLevel;
import com.aijobhunter.profile.domain.SkillProficiency;
import com.aijobhunter.profile.repo.CandidateProfileRepository;
import com.aijobhunter.profile.web.dto.ProfileDtos.SkillDto;
import com.aijobhunter.profile.web.dto.ProfileDtos.UpsertProfileRequest;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProfileServiceTest {

    private CandidateProfileRepository repository;
    private SkillExtractionPort skillExtractionPort;
    private ProfileService service;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        repository = mock(CandidateProfileRepository.class);
        skillExtractionPort = mock(SkillExtractionPort.class);
        service = new ProfileService(repository, skillExtractionPort);
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@t.com", "h", true, Set.of("CANDIDATE"));
    }

    @Test
    void getOrCreateCreatesWhenMissing() {
        when(repository.findByUserIdAndTenantIdAndDeletedAtIsNull(principal.getUserId(), principal.getTenantId()))
                .thenReturn(Optional.empty());
        when(repository.save(any(CandidateProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        var profile = service.getOrCreateMine(principal);
        assertEquals(principal.getUserId(), profile.getUserId());
    }

    @Test
    void upsertReplacesSkills() {
        CandidateProfile existing = new CandidateProfile(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId());
        when(repository.findByUserIdAndTenantIdAndDeletedAtIsNull(principal.getUserId(), principal.getTenantId()))
                .thenReturn(Optional.of(existing));
        when(repository.save(any(CandidateProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        var profile = service.upsertMine(
                principal,
                new UpsertProfileRequest(
                        "Headline",
                        "Summary",
                        "Remote",
                        RemotePreference.REMOTE,
                        SeniorityLevel.SENIOR,
                        100000,
                        150000,
                        "USD",
                        "resume",
                        List.of(new SkillDto(null, "Java", SkillProficiency.EXPERT)),
                        List.of(),
                        List.of()));

        assertEquals(1, profile.getSkills().size());
        assertEquals("Java", profile.getSkills().getFirst().getName());
        assertEquals(SeniorityLevel.SENIOR, profile.getSeniority());
    }

    @Test
    void extractSkillsDelegatesToPort() {
        when(skillExtractionPort.extractSkills(principal.getTenantId(), "text"))
                .thenReturn(List.of("Kotlin"));
        assertEquals(List.of("Kotlin"), service.extractSkills(principal, "text"));
    }
}
