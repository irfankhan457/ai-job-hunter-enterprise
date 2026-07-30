package com.aijobhunter.applicationmanagement.application.workflow;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.applicationmanagement.domain.model.ApplicationStatus;
import org.junit.jupiter.api.Test;

class ApplicationStatusWorkflowTest {

    private final ApplicationStatusWorkflow workflow = new ApplicationStatusWorkflow();

    @Test
    void allowsHappyPathAndBlocksTerminal() {
        assertTrue(workflow.canTransition(ApplicationStatus.DRAFT, ApplicationStatus.APPLIED));
        assertTrue(workflow.canTransition(ApplicationStatus.APPLIED, ApplicationStatus.INTERVIEW));
        assertTrue(workflow.canTransition(ApplicationStatus.INTERVIEW, ApplicationStatus.OFFER));
        assertTrue(workflow.canTransition(ApplicationStatus.OFFER, ApplicationStatus.ACCEPTED));

        assertFalse(workflow.canTransition(ApplicationStatus.REJECTED, ApplicationStatus.APPLIED));
        assertFalse(workflow.canTransition(ApplicationStatus.WITHDRAWN, ApplicationStatus.OFFER));
        assertFalse(workflow.canTransition(ApplicationStatus.APPLIED, ApplicationStatus.DRAFT));
        assertTrue(workflow.isTerminal(ApplicationStatus.ACCEPTED));
    }
}
