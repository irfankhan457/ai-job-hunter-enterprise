package com.aijobhunter.coverletterintelligence.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.common.error.ApiException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CoverLetterWorkspaceTest {

    @Test
    void createRegistersEventAndDefaults() {
        UUID tenant = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        CoverLetterWorkspace ws = new CoverLetterWorkspace(
                null, tenant, owner, UUID.randomUUID(), UUID.randomUUID(), "Acme Backend");
        assertEquals(CoverLetterStatus.DRAFT, ws.getStatus());
        assertEquals(Tone.PROFESSIONAL, ws.getTone());
        assertEquals(Language.EN, ws.getLanguage());
        assertEquals(0, ws.getLatestVersionNumber());
        assertFalse(ws.pullDomainEvents().isEmpty());
    }

    @Test
    void ownershipAndArchive() {
        UUID tenant = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        CoverLetterWorkspace ws = new CoverLetterWorkspace(
                null, tenant, owner, UUID.randomUUID(), UUID.randomUUID(), "Letter");
        ws.assertOwnedBy(owner);
        assertThrows(ApiException.class, () -> ws.assertOwnedBy(UUID.randomUUID()));
        ws.activate();
        assertEquals(CoverLetterStatus.ACTIVE, ws.getStatus());
        ws.archive();
        assertEquals(CoverLetterStatus.ARCHIVED, ws.getStatus());
        assertTrue(ws.isDeleted());
        assertThrows(ApiException.class, () -> ws.rename("x"));
    }

    @Test
    void preferencesAndActiveVersion() {
        CoverLetterWorkspace ws = new CoverLetterWorkspace(
                null,
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Letter");
        ws.updatePreferences(Tone.CONFIDENT, Language.ES, "SHORT", "{\"sections\":[\"intro\"]}");
        assertEquals(Tone.CONFIDENT, ws.getTone());
        assertEquals(Language.ES, ws.getLanguage());
        assertEquals("SHORT", ws.getTargetLength());
        UUID versionId = UUID.randomUUID();
        ws.setActiveVersion(versionId, 1);
        assertEquals(versionId, ws.getActiveVersionId());
        assertEquals(1, ws.getLatestVersionNumber());
        assertEquals(2, ws.nextVersionNumber());
        assertEquals(CoverLetterStatus.ACTIVE, ws.getStatus());
    }

    @Test
    void versionRequiresBody() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CoverLetterVersion(
                        null, UUID.randomUUID(), UUID.randomUUID(), 1, "  ", Tone.PROFESSIONAL, Language.EN));
    }

    @Test
    void feedbackRatingBounds() {
        assertThrows(
                ApiException.class,
                () -> new CoverLetterFeedback(
                        null,
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        0));
        CoverLetterFeedback fb = new CoverLetterFeedback(
                null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 5);
        assertEquals(5, fb.getRating());
    }
}
