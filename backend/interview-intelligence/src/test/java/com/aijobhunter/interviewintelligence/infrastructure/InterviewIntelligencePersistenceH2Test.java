package com.aijobhunter.interviewintelligence.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.interviewintelligence.domain.model.AiStatus;
import com.aijobhunter.interviewintelligence.domain.model.ConfidenceLevel;
import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import com.aijobhunter.interviewintelligence.domain.model.LearningItemStatus;
import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockMode;
import com.aijobhunter.interviewintelligence.domain.model.MockQuestionItem;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import com.aijobhunter.interviewintelligence.domain.model.ModelAnswer;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import com.aijobhunter.interviewintelligence.domain.model.QuestionSource;
import com.aijobhunter.interviewintelligence.domain.port.InterviewPrepRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.MockInterviewRepositoryPort;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.InterviewAiAuditRepositoryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.InterviewPrepRepositoryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.MockInterviewRepositoryAdapter;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = InterviewIntelligencePersistenceH2Test.TestApp.class)
@Transactional
class InterviewIntelligencePersistenceH2Test {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:ii;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.interviewintelligence.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.interviewintelligence.infrastructure.persistence")
    @Import({
        InterviewPrepRepositoryAdapter.class,
        MockInterviewRepositoryAdapter.class,
        InterviewAiAuditRepositoryAdapter.class
    })
    static class TestApp {
    }

    @Autowired
    InterviewPrepRepositoryPort prepRepository;

    @Autowired
    MockInterviewRepositoryPort mockRepository;

    @Test
    void persistsWorkspaceQuestionsModelAnswerAndMockGraph() {
        UUID tenant = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        UUID profile = UUID.randomUUID();
        UUID job = UUID.randomUUID();

        InterviewPrepWorkspace workspace =
                new InterviewPrepWorkspace(null, tenant, owner, profile, job, null);
        workspace.markGenerating();
        workspace.markReady(AiStatus.NONE);
        workspace = prepRepository.saveWorkspace(workspace);

        InterviewQuestion question = new InterviewQuestion(
                null,
                tenant,
                workspace.getId(),
                QuestionCategory.ROLE,
                Difficulty.MEDIUM,
                "Tell me about a system you designed.",
                QuestionSource.DETERMINISTIC,
                ConfidenceLevel.HIGH,
                1);
        question = prepRepository.saveQuestion(question);

        ModelAnswer answer = new ModelAnswer(
                null, tenant, question.getId(), "Outline architecture trade-offs and outcomes.", ConfidenceLevel.HIGH);
        prepRepository.saveModelAnswer(answer);

        LearningPlanItem item =
                new LearningPlanItem(null, tenant, workspace.getId(), "System design fundamentals", 1, 45);
        item = prepRepository.saveLearningItem(item);
        item.markDone();
        prepRepository.saveLearningItem(item);

        MockInterviewSession session =
                new MockInterviewSession(null, tenant, workspace.getId(), owner, MockMode.QUICK, "{}");
        session.start();
        session = mockRepository.saveSession(session);

        MockQuestionItem mockItem = new MockQuestionItem(
                null, tenant, session.getId(), question.getId(), 0, question.getBody(), 120);
        mockRepository.saveItems(List.of(mockItem));

        session.complete(88);
        mockRepository.saveSession(session);

        assertTrue(prepRepository.findWorkspace(tenant, workspace.getId()).isPresent());
        assertEquals(1, prepRepository.listQuestions(tenant, workspace.getId()).size());
        assertTrue(prepRepository.findModelAnswerByQuestion(tenant, question.getId()).isPresent());
        assertEquals(
                LearningItemStatus.DONE,
                prepRepository.listLearningItems(tenant, workspace.getId()).getFirst().getStatus());
        assertEquals(
                MockSessionStatus.COMPLETED,
                mockRepository.findSession(tenant, session.getId()).orElseThrow().getStatus());
        assertEquals(1, mockRepository.listItems(tenant, session.getId()).size());
        assertEquals(
                1,
                prepRepository
                        .findActiveByProfileAndJob(tenant, profile, job)
                        .stream()
                        .count());
    }
}
