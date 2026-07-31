package com.aijobhunter.interviewintelligence.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.interviewintelligence.domain.event.InterviewPrepCreated;
import com.aijobhunter.interviewintelligence.domain.event.InterviewPrepReady;
import com.aijobhunter.interviewintelligence.domain.model.AiStatus;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.PrepWorkspaceStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InterviewPrepWorkspaceTest {

    @Test
    void createRegistersDomainEvent() {
        UUID tenant = UUID.randomUUID();
        InterviewPrepWorkspace ws = new InterviewPrepWorkspace(
                null, tenant, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null);
        assertEquals(PrepWorkspaceStatus.DRAFT, ws.getStatus());
        assertEquals(1, ws.peekDomainEvents().size());
        assertTrue(ws.pullDomainEvents().getFirst() instanceof InterviewPrepCreated);
        assertTrue(ws.pullDomainEvents().isEmpty());
    }

    @Test
    void lifecycleTransitions() {
        InterviewPrepWorkspace ws = newWorkspace();
        ws.markGenerating();
        assertEquals(PrepWorkspaceStatus.GENERATING, ws.getStatus());
        ws.markReady(AiStatus.FULL);
        assertEquals(PrepWorkspaceStatus.READY, ws.getStatus());
        assertTrue(ws.pullDomainEvents().stream().anyMatch(e -> e instanceof InterviewPrepReady));
        ws.markInProgress();
        assertEquals(PrepWorkspaceStatus.IN_PROGRESS, ws.getStatus());
        ws.markCompleted();
        assertEquals(PrepWorkspaceStatus.COMPLETED, ws.getStatus());
    }

    @Test
    void readinessBounds() {
        InterviewPrepWorkspace ws = newWorkspace();
        ws.updateReadiness(80, "{\"mock\":80}");
        assertEquals(80, ws.getReadinessScore());
        assertThrows(IllegalArgumentException.class, () -> ws.updateReadiness(101, null));
    }

    @Test
    void archiveSoftDeletes() {
        InterviewPrepWorkspace ws = newWorkspace();
        ws.archive();
        assertEquals(PrepWorkspaceStatus.ARCHIVED, ws.getStatus());
        assertTrue(ws.isDeleted());
        assertThrows(IllegalStateException.class, () -> ws.markReady(AiStatus.FULL));
    }

    @Test
    void cannotMarkInProgressFromDraft() {
        InterviewPrepWorkspace ws = newWorkspace();
        assertThrows(IllegalStateException.class, ws::markInProgress);
        assertFalse(ws.getStatus() == PrepWorkspaceStatus.IN_PROGRESS);
    }

    private static InterviewPrepWorkspace newWorkspace() {
        return new InterviewPrepWorkspace(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                null);
    }
}
