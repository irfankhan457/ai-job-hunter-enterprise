package com.aijobhunter.aicareercoach.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aicareercoach.domain.event.CareerWorkspaceCreated;
import com.aijobhunter.common.error.ApiException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CareerCoachWorkspaceTest {

    @Test
    void createRaisesDomainEvent() {
        UUID tenant = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(null, tenant, owner, "My Career Plan");
        assertEquals(CoachWorkspaceStatus.DRAFT, ws.getStatus());
        assertEquals(1, ws.peekDomainEvents().size());
        assertTrue(ws.peekDomainEvents().getFirst() instanceof CareerWorkspaceCreated);
        assertEquals(owner, ((CareerWorkspaceCreated) ws.peekDomainEvents().getFirst()).ownerUserId());
    }

    @Test
    void progressBounds() {
        CareerCoachWorkspace ws =
                new CareerCoachWorkspace(null, UUID.randomUUID(), UUID.randomUUID(), "Plan");
        assertThrows(ApiException.class, () -> ws.updateOverallProgress(101));
        ws.updateOverallProgress(55);
        assertEquals(55, ws.getOverallProgressPct());
    }

    @Test
    void ownershipAndArchive() {
        UUID owner = UUID.randomUUID();
        CareerCoachWorkspace ws = new CareerCoachWorkspace(null, UUID.randomUUID(), owner, "Plan");
        assertThrows(ApiException.class, () -> ws.assertOwnedBy(UUID.randomUUID()));
        ws.assertOwnedBy(owner);
        ws.activate();
        assertEquals(CoachWorkspaceStatus.ACTIVE, ws.getStatus());
        ws.archive();
        assertEquals(CoachWorkspaceStatus.ARCHIVED, ws.getStatus());
        assertTrue(ws.isDeleted());
        assertThrows(ApiException.class, () -> ws.rename("x"));
    }

    @Test
    void requiresTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CareerCoachWorkspace(null, UUID.randomUUID(), UUID.randomUUID(), "  "));
    }

    @Test
    void pullEventsClears() {
        CareerCoachWorkspace ws =
                new CareerCoachWorkspace(null, UUID.randomUUID(), UUID.randomUUID(), "Plan");
        assertFalse(ws.pullDomainEvents().isEmpty());
        assertTrue(ws.pullDomainEvents().isEmpty());
    }
}
