package com.aijobhunter.profileintelligence.application.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CreateProfileRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ExperienceRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SkillRequest;
import com.aijobhunter.profileintelligence.domain.model.CandidateProfile;
import com.aijobhunter.profileintelligence.domain.model.SeniorityLevel;
import com.aijobhunter.profileintelligence.domain.model.SkillProficiency;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProfileMapperTest {

    private final ProfileMapper mapper = new ProfileMapper();

    @Test
    void mapsCreateAndToResponse() {
        CandidateProfile profile =
                new CandidateProfile(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "Temp");
        CreateProfileRequest request = new CreateProfileRequest(
                "Grace Hopper",
                "Admiral",
                "COBOL pioneer",
                "grace@example.com",
                null,
                "Arlington",
                "US",
                SeniorityLevel.EXECUTIVE,
                40,
                false,
                List.of(new SkillRequest(null, "COBOL", "lang", SkillProficiency.EXPERT, 30)),
                List.of(new ExperienceRequest(
                        null,
                        "Admiral",
                        "US Navy",
                        "US",
                        null,
                        LocalDate.of(1940, 1, 1),
                        null,
                        true,
                        "Leadership")),
                null,
                null,
                null,
                null,
                null,
                null);

        mapper.applyCreate(profile, request);
        var response = mapper.toResponse(profile);
        assertEquals("Grace Hopper", response.displayName());
        assertEquals(1, response.skills().size());
        assertEquals(1, response.experiences().size());
        assertEquals(SeniorityLevel.EXECUTIVE, response.seniority());

        var summary = mapper.toSummary(profile);
        assertEquals(1, summary.skillCount());
        assertNotNull(summary.displayName());
    }
}
