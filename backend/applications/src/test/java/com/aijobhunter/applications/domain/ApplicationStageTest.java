package com.aijobhunter.applications.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ApplicationStageTest {

    @Test
    void allowsExpectedHappyPath() {
        assertTrue(ApplicationStage.SAVED.canTransitionTo(ApplicationStage.PREPARING));
        assertTrue(ApplicationStage.PREPARING.canTransitionTo(ApplicationStage.APPLIED));
        assertTrue(ApplicationStage.APPLIED.canTransitionTo(ApplicationStage.INTERVIEW));
        assertTrue(ApplicationStage.INTERVIEW.canTransitionTo(ApplicationStage.OFFER));
        assertTrue(ApplicationStage.SAVED.canTransitionTo(ApplicationStage.APPLIED));
    }

    @Test
    void rejectsTerminalAndIdentityTransitions() {
        assertFalse(ApplicationStage.REJECTED.canTransitionTo(ApplicationStage.APPLIED));
        assertFalse(ApplicationStage.WITHDRAWN.canTransitionTo(ApplicationStage.SAVED));
        assertFalse(ApplicationStage.SAVED.canTransitionTo(ApplicationStage.SAVED));
        assertFalse(ApplicationStage.OFFER.canTransitionTo(ApplicationStage.INTERVIEW));
    }
}
