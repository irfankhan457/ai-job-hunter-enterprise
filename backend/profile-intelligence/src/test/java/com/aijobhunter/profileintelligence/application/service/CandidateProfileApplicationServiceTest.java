package com.aijobhunter.profileintelligence.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CreateProfileRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SkillRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.UpdateProfileRequest;
import com.aijobhunter.profileintelligence.application.mapper.ProfileMapper;
import com.aijobhunter.profileintelligence.application.port.CandidateProfileRepositoryPort;
import com.aijobhunter.profileintelligence.domain.model.CandidateProfile;
import com.aijobhunter.profileintelligence.domain.model.SeniorityLevel;
import com.aijobhunter.profileintelligence.domain.model.SkillProficiency;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CandidateProfileApplicationServiceTest {

    @Mock
    CandidateProfileRepositoryPort repository;

    ProfileMapper mapper = new ProfileMapper();
    CandidateProfileApplicationService service;

    UUID tenantId = UUID.randomUUID();
    UUID userId = UUID.randomUUID();
    UserPrincipal principal;

    @BeforeEach
    void setUp() {
        service = new CandidateProfileApplicationService(repository, mapper, new ObjectMapper());
        principal = new UserPrincipal(userId, tenantId, "c@example.com", "x", true, Set.of("CANDIDATE"));
    }

    @Test
    void createPersistsProfile() {
        when(repository.existsByUserAndTenant(userId, tenantId)).thenReturn(false);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CreateProfileRequest request = new CreateProfileRequest(
                "Ada Lovelace",
                "Engineer",
                "Summary",
                "ada@example.com",
                null,
                "London",
                "GB",
                SeniorityLevel.SENIOR,
                10,
                true,
                List.of(new SkillRequest(null, "Java", "lang", SkillProficiency.EXPERT, 8)),
                null,
                null,
                null,
                null,
                null,
                null,
                null);

        ProfileResponse response = service.create(principal, request);
        assertEquals("Ada Lovelace", response.displayName());
        assertEquals(1, response.skills().size());
        assertEquals(1, response.profileVersion());
        verify(repository).save(any(CandidateProfile.class));
    }

    @Test
    void createRejectsDuplicate() {
        when(repository.existsByUserAndTenant(userId, tenantId)).thenReturn(true);
        CreateProfileRequest request = new CreateProfileRequest(
                "Ada", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        ApiException ex = assertThrows(ApiException.class, () -> service.create(principal, request));
        assertEquals(409, ex.getStatus().value());
    }

    @Test
    void updateIncrementsBusinessVersionAndSnapshots() {
        CandidateProfile existing =
                new CandidateProfile(UUID.randomUUID(), tenantId, userId, "Ada");
        when(repository.findByIdAndTenant(existing.getId(), tenantId)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest(
                "Ada Lovelace",
                "Lead",
                null,
                null,
                null,
                null,
                null,
                SeniorityLevel.LEAD,
                12,
                true,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);

        ProfileResponse response = service.update(principal, existing.getId(), request);
        assertEquals(2, response.profileVersion());
        assertEquals("Ada Lovelace", response.displayName());
        assertEquals(1, existing.getVersionHistory().size());
    }

    @Test
    void updateDetectsOptimisticConflict() {
        CandidateProfile existing =
                new CandidateProfile(UUID.randomUUID(), tenantId, userId, "Ada");
        when(repository.findByIdAndTenant(existing.getId(), tenantId)).thenReturn(Optional.of(existing));

        UpdateProfileRequest request = new UpdateProfileRequest(
                "Ada", null, null, null, null, null, null, null, null, true, 99L, null, null, null, null, null, null, null, null);

        ApiException ex = assertThrows(ApiException.class, () -> service.update(principal, existing.getId(), request));
        assertEquals(409, ex.getStatus().value());
    }

    @Test
    void getNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndTenant(id, tenantId)).thenReturn(Optional.empty());
        ApiException ex = assertThrows(ApiException.class, () -> service.get(principal, id));
        assertEquals(404, ex.getStatus().value());
    }

    @Test
    void deleteSoftDeletes() {
        CandidateProfile existing =
                new CandidateProfile(UUID.randomUUID(), tenantId, userId, "Ada");
        when(repository.findByIdAndTenant(existing.getId(), tenantId)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.delete(principal, existing.getId());

        ArgumentCaptor<CandidateProfile> captor = ArgumentCaptor.forClass(CandidateProfile.class);
        verify(repository).save(captor.capture());
        assertTrue(captor.getValue().isDeleted());
    }

    @Test
    void candidateCannotAccessOtherUserProfile() {
        CandidateProfile other =
                new CandidateProfile(UUID.randomUUID(), tenantId, UUID.randomUUID(), "Other");
        when(repository.findByIdAndTenant(other.getId(), tenantId)).thenReturn(Optional.of(other));
        ApiException ex = assertThrows(ApiException.class, () -> service.get(principal, other.getId()));
        assertEquals(403, ex.getStatus().value());
    }
}
