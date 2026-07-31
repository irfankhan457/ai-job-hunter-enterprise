package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.MockAnswer;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockQuestionItem;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import com.aijobhunter.interviewintelligence.domain.port.MockInterviewRepositoryPort;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class MockInterviewRepositoryAdapter implements MockInterviewRepositoryPort {

    private final SpringDataMockInterviewSessionRepository sessions;
    private final SpringDataMockQuestionItemRepository items;
    private final SpringDataMockAnswerRepository answers;

    public MockInterviewRepositoryAdapter(
            SpringDataMockInterviewSessionRepository sessions,
            SpringDataMockQuestionItemRepository items,
            SpringDataMockAnswerRepository answers) {
        this.sessions = sessions;
        this.items = items;
        this.answers = answers;
    }

    @Override
    public MockInterviewSession saveSession(MockInterviewSession session) {
        return sessions.save(session);
    }

    @Override
    public Optional<MockInterviewSession> findSession(UUID tenantId, UUID sessionId) {
        return sessions.findByIdAndTenantIdAndDeletedAtIsNull(sessionId, tenantId);
    }

    @Override
    public List<MockInterviewSession> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return sessions.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public List<MockInterviewSession> listByOwner(UUID tenantId, UUID ownerUserId) {
        return sessions.findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, ownerUserId);
    }

    @Override
    public List<MockInterviewSession> findOpenSessionsForExpiry(Instant olderThan, int limit) {
        return sessions.findOpenForExpiry(
                List.of(
                        MockSessionStatus.CREATED,
                        MockSessionStatus.READY,
                        MockSessionStatus.IN_PROGRESS,
                        MockSessionStatus.PAUSED),
                olderThan,
                PageRequest.of(0, Math.max(1, limit)));
    }

    @Override
    public List<MockQuestionItem> saveItems(Collection<MockQuestionItem> itemList) {
        if (itemList == null || itemList.isEmpty()) {
            return List.of();
        }
        return items.saveAll(itemList);
    }

    @Override
    public List<MockQuestionItem> listItems(UUID tenantId, UUID sessionId) {
        return items.findByTenantIdAndSessionIdAndDeletedAtIsNullOrderByOrdinalAsc(tenantId, sessionId);
    }

    @Override
    public MockAnswer saveAnswer(MockAnswer answer) {
        return answers.save(answer);
    }

    @Override
    public List<MockAnswer> listAnswers(UUID tenantId, UUID sessionId) {
        return answers.findByTenantIdAndSessionIdAndDeletedAtIsNull(tenantId, sessionId);
    }

    @Override
    public List<MockAnswer> listAnswersForSessions(UUID tenantId, Collection<UUID> sessionIds) {
        if (sessionIds == null || sessionIds.isEmpty()) {
            return List.of();
        }
        return answers.findByTenantIdAndSessionIdInAndDeletedAtIsNull(tenantId, sessionIds);
    }

    @Override
    public Optional<MockAnswer> findAnswerByItem(UUID tenantId, UUID mockItemId) {
        return answers.findByTenantIdAndMockItemIdAndDeletedAtIsNull(tenantId, mockItemId);
    }
}
