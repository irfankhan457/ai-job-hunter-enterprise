package com.aijobhunter.profileintelligence.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.profileintelligence.domain.model.CandidateProfile;
import com.aijobhunter.profileintelligence.domain.model.ProfileSkill;
import com.aijobhunter.profileintelligence.domain.model.SkillProficiency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CandidateProfileTest {

    @Test
    void replaceSkillsAndVersionSnapshot() {
        CandidateProfile profile =
                new CandidateProfile(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "Ada");
        profile.replaceSkills(List.of(new ProfileSkill(null, "Java", "lang", SkillProficiency.ADVANCED, 5, 0)));
        assertEquals(1, profile.getSkills().size());
        assertEquals("Java", profile.getSkills().getFirst().getName());

        profile.recordVersionSnapshot("{}", "test", UUID.randomUUID());
        assertEquals(2, profile.getProfileVersion());
        assertEquals(1, profile.getVersionHistory().size());
        assertEquals(1, profile.getVersionHistory().getFirst().getVersionNumber());

        profile.softDelete();
        assertTrue(profile.isDeleted());
    }
}
