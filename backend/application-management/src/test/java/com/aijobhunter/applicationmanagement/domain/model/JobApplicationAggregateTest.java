package com.aijobhunter.applicationmanagement.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aijobhunter.common.error.ApiException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JobApplicationAggregateTest {

    @Test
    void transitionsStatusAndTracksRejection() {
        JobApplicationAggregate app = new JobApplicationAggregate(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                null,
                null,
                "Backend Engineer",
                "Acme");

        assertEquals(ApplicationStatus.DRAFT, app.getStatus());
        assertEquals(1, app.getStatusVersion());

        app.transitionTo(ApplicationStatus.APPLIED, null);
        assertEquals(ApplicationStatus.APPLIED, app.getStatus());
        assertNotNull(app.getAppliedAt());
        assertEquals(2, app.getStatusVersion());

        app.transitionTo(ApplicationStatus.REJECTED, "Not a fit");
        assertEquals(ApplicationStatus.REJECTED, app.getStatus());
        assertEquals("Not a fit", app.getRejectionReason());
        assertNotNull(app.getRejectedAt());
    }

    @Test
    void rejectsInvalidTransition() {
        JobApplicationAggregate app = new JobApplicationAggregate(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                null,
                null,
                "Title",
                "Co");
        app.transitionTo(ApplicationStatus.WITHDRAWN, "Changed mind");
        assertThrows(ApiException.class, () -> app.transitionTo(ApplicationStatus.APPLIED, null));
    }
}
