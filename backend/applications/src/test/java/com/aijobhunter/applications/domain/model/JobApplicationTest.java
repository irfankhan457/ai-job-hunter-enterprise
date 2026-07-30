package com.aijobhunter.applications.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.applications.domain.ApplicationStage;
import com.aijobhunter.applications.domain.event.ApplicationCreatedEvent;
import com.aijobhunter.applications.domain.event.ApplicationStageChangedEvent;
import com.aijobhunter.common.ddd.DomainException;
import com.aijobhunter.common.ddd.DomainEvent;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JobApplicationTest {

    @Test
    void createRaisesApplicationCreatedEvent() {
        JobApplication app = JobApplication.create(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "note",
                "Java Engineer",
                "Acme");

        List<DomainEvent> events = app.pullDomainEvents();
        assertEquals(1, events.size());
        assertTrue(events.getFirst() instanceof ApplicationCreatedEvent);
        assertEquals(ApplicationStage.SAVED, app.getStage());
    }

    @Test
    void transitionEnforcesInvariantsAndRaisesEvent() {
        JobApplication app = JobApplication.create(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                null,
                "Role",
                "Co");
        app.pullDomainEvents();

        ApplicationStageChangedEvent changed =
                app.transitionTo(ApplicationStage.PREPARING, app.getUserId(), "prep", "Role");
        assertEquals(ApplicationStage.SAVED, changed.fromStage());
        assertEquals(ApplicationStage.PREPARING, changed.toStage());
        assertEquals(ApplicationStage.PREPARING, app.getStage());
        assertEquals(1, app.pullDomainEvents().size());
    }

    @Test
    void rejectsIllegalTransition() {
        JobApplication app = JobApplication.create(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                null,
                "Role",
                "Co");
        app.pullDomainEvents();
        app.transitionTo(ApplicationStage.REJECTED, app.getUserId(), null, "Role");
        app.pullDomainEvents();

        assertThrows(
                DomainException.class,
                () -> app.transitionTo(ApplicationStage.APPLIED, app.getUserId(), null, "Role"));
    }
}
