package com.aijobhunter.interviewintelligence.domain.port;

import com.aijobhunter.interviewintelligence.domain.model.MockAnswer;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockQuestionItem;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MockInterviewRepositoryPort {

    MockInterviewSession saveSession(MockInterviewSession session);

    Optional<MockInterviewSession> findSession(UUID tenantId, UUID sessionId);

    List<MockInterviewSession> listByWorkspace(UUID tenantId, UUID workspaceId);

    List<MockInterviewSession> listByOwner(UUID tenantId, UUID ownerUserId);

    /**
     * Open sessions (CREATED/READY/IN_PROGRESS/PAUSED) candidates for expiry, ordered by oldest activity.
     */
    List<MockInterviewSession> findOpenSessionsForExpiry(Instant olderThan, int limit);

    List<MockQuestionItem> saveItems(Collection<MockQuestionItem> items);

    List<MockQuestionItem> listItems(UUID tenantId, UUID sessionId);

    MockAnswer saveAnswer(MockAnswer answer);

    List<MockAnswer> listAnswers(UUID tenantId, UUID sessionId);

    /** Batch load answers for many sessions (avoids N+1). */
    List<MockAnswer> listAnswersForSessions(UUID tenantId, Collection<UUID> sessionIds);

    Optional<MockAnswer> findAnswerByItem(UUID tenantId, UUID mockItemId);
}
