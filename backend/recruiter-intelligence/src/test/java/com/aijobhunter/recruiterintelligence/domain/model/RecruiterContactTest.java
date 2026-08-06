package com.aijobhunter.recruiterintelligence.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.common.error.ApiException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RecruiterContactTest {

    @Test
    void requiresName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RecruiterContact(null, UUID.randomUUID(), UUID.randomUUID(), " "));
    }

    @Test
    void recordContactBumpsScore() {
        RecruiterContact c = new RecruiterContact(null, UUID.randomUUID(), UUID.randomUUID(), "Jane");
        c.recordContact(Instant.now());
        assertEquals(2.0, c.getRelationshipScore());
        assertTrue(c.getLastContactedAt() != null);
    }

    @Test
    void ratingBounds() {
        RecruiterContact c = new RecruiterContact(null, UUID.randomUUID(), UUID.randomUUID(), "Jane");
        assertThrows(
                ApiException.class,
                () -> c.applyContactFields(
                        null, null, null, null, null, null, null, null, null, null, 6, null, null));
    }
}
