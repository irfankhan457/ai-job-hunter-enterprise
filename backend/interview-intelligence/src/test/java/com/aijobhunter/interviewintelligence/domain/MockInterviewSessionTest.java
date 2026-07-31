package com.aijobhunter.interviewintelligence.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.interviewintelligence.domain.event.MockInterviewCompleted;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockMode;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MockInterviewSessionTest {

    @Test
    void lifecycleReadyStartPauseResumeComplete() {
        MockInterviewSession session = newSession();
        session.markReady(3);
        assertEquals(MockSessionStatus.READY, session.getStatus());
        session.start();
        assertEquals(MockSessionStatus.IN_PROGRESS, session.getStatus());
        session.pause();
        assertEquals(MockSessionStatus.PAUSED, session.getStatus());
        session.resume();
        assertEquals(MockSessionStatus.IN_PROGRESS, session.getStatus());
        session.advanceAfterAnswer(30);
        session.advanceAfterAnswer(40);
        session.advanceAfterAnswer(20);
        assertTrue(session.isComplete());
        session.complete(80.0, "{\"averageScore\":80}");
        assertEquals(MockSessionStatus.COMPLETED, session.getStatus());
        assertEquals(80.0, session.getOverallScore());
        assertEquals(90, session.getTotalTimeSec());
        assertTrue(session.pullDomainEvents().stream().anyMatch(e -> e instanceof MockInterviewCompleted));
    }

    @Test
    void cannotDoubleStart() {
        MockInterviewSession session = newSession();
        session.markReady(2);
        session.start();
        assertThrows(IllegalStateException.class, session::start);
    }

    @Test
    void cancelFromInProgress() {
        MockInterviewSession session = newSession();
        session.markReady(2);
        session.start();
        session.cancel();
        assertEquals(MockSessionStatus.CANCELLED, session.getStatus());
    }

    @Test
    void expireFromReady() {
        MockInterviewSession session = newSession();
        session.markReady(1);
        session.expire();
        assertEquals(MockSessionStatus.EXPIRED, session.getStatus());
    }

    @Test
    void abandonDelegatesToCancel() {
        MockInterviewSession session = newSession();
        session.markReady(1);
        session.start();
        session.abandon();
        assertEquals(MockSessionStatus.CANCELLED, session.getStatus());
    }

    @Test
    void modeDefaultCounts() {
        assertEquals(5, MockMode.QUICK.defaultQuestionCount());
        assertEquals(10, MockMode.STANDARD.defaultQuestionCount());
        assertEquals(15, MockMode.DEEP.defaultQuestionCount());
    }

    private static MockInterviewSession newSession() {
        return new MockInterviewSession(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                MockMode.QUICK,
                "{}");
    }
}
