package com.aijobhunter.aicareercoach.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aicareercoach.application.port.CareerActionItemRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerAiAuditRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerCoachWorkspaceRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerGoalRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerMilestoneRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerProgressRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerRecommendationRepositoryPort;
import com.aijobhunter.aicareercoach.application.port.CareerRoadmapRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.ActionItemStatus;
import com.aijobhunter.aicareercoach.domain.model.CareerActionItem;
import com.aijobhunter.aicareercoach.domain.model.CareerAiAuditEntry;
import com.aijobhunter.aicareercoach.domain.model.CareerCoachWorkspace;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerMilestone;
import com.aijobhunter.aicareercoach.domain.model.CareerProgress;
import com.aijobhunter.aicareercoach.domain.model.CareerRecommendation;
import com.aijobhunter.aicareercoach.domain.model.CareerRoadmap;
import com.aijobhunter.aicareercoach.domain.model.CoachWorkspaceStatus;
import com.aijobhunter.aicareercoach.domain.model.GoalStatus;
import com.aijobhunter.aicareercoach.domain.model.MilestoneStatus;
import com.aijobhunter.aicareercoach.domain.model.RecommendationCategory;
import com.aijobhunter.aicareercoach.domain.model.RoadmapStatus;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = CareerCoachRepositoryH2IntegrationTest.TestApp.class)
@Transactional
@TestPropertySource(
        properties = {
            "spring.application.name=ai-career-coach-repo-h2",
            "spring.main.allow-bean-definition-overriding=true"
        })
class CareerCoachRepositoryH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:ccrepo;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.aicareercoach.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.aicareercoach.infrastructure.persistence")
    @ComponentScan(
            basePackageClasses = {
                CareerCoachWorkspaceRepositoryAdapter.class,
                CareerGoalRepositoryAdapter.class,
                CareerRoadmapRepositoryAdapter.class,
                CareerMilestoneRepositoryAdapter.class,
                CareerRecommendationRepositoryAdapter.class,
                CareerActionItemRepositoryAdapter.class,
                CareerProgressRepositoryAdapter.class,
                CareerAiAuditRepositoryAdapter.class
            },
            excludeFilters =
                    @ComponentScan.Filter(
                            type = org.springframework.context.annotation.FilterType.REGEX,
                            pattern = ".*H2IntegrationTest(\\$.*)?"))
    static class TestApp {
    }

    @Autowired
    CareerCoachWorkspaceRepositoryPort workspaces;

    @Autowired
    CareerGoalRepositoryPort goals;

    @Autowired
    CareerRoadmapRepositoryPort roadmaps;

    @Autowired
    CareerMilestoneRepositoryPort milestones;

    @Autowired
    CareerRecommendationRepositoryPort recommendations;

    @Autowired
    CareerActionItemRepositoryPort actions;

    @Autowired
    CareerProgressRepositoryPort progress;

    @Autowired
    CareerAiAuditRepositoryPort audits;

    @Test
    void persistFullGraph() {
        UUID tenant = UUID.randomUUID();
        UUID owner = UUID.randomUUID();

        CareerCoachWorkspace ws = workspaces.save(new CareerCoachWorkspace(null, tenant, owner, "Career Plan"));
        ws.activate();
        ws = workspaces.save(ws);
        assertEquals(CoachWorkspaceStatus.ACTIVE, ws.getStatus());

        CareerGoal goal = goals.save(new CareerGoal(null, tenant, ws.getId(), "Become Staff Engineer"));
        goal.update(null, "Lead platform work", "Staff Engineer", null, null, GoalStatus.IN_PROGRESS, null);
        goals.save(goal);

        CareerRoadmap roadmap = roadmaps.save(new CareerRoadmap(null, tenant, ws.getId(), "12-month path", 1));
        roadmap.markGenerated("Focus on system design and leadership", "stub", "career.roadmap", "1.0.0");
        roadmap.activate();
        roadmap = roadmaps.save(roadmap);
        assertEquals(RoadmapStatus.ACTIVE, roadmap.getStatus());

        CareerMilestone milestone =
                milestones.save(new CareerMilestone(null, tenant, roadmap.getId(), ws.getId(), "System design", 0));
        milestone.complete();
        milestones.save(milestone);
        assertEquals(
                MilestoneStatus.COMPLETED,
                milestones.findById(tenant, milestone.getId()).orElseThrow().getStatus());

        CareerRecommendation rec = recommendations.save(new CareerRecommendation(
                null, tenant, ws.getId(), RecommendationCategory.SKILL, "Practice system design"));
        rec.applyBody("Weekly mock design sessions", 0.8, "ai", "/app/mock");
        recommendations.save(rec);

        CareerActionItem action = actions.save(new CareerActionItem(null, tenant, ws.getId(), "Book mock interview", 0));
        action.linkMilestone(milestone.getId());
        action.start();
        actions.save(action);
        assertEquals(ActionItemStatus.IN_PROGRESS, action.getStatus());

        progress.save(new CareerProgress(null, tenant, ws.getId(), "readiness", 72.5, "score", Instant.now()));
        audits.save(new CareerAiAuditEntry(
                null, ws.getId(), tenant, "roadmap.generate", "stub", "career.roadmap", "1.0.0", "req-1", 100, "ok"));

        assertTrue(workspaces.findById(tenant, ws.getId()).isPresent());
        assertEquals(1, goals.listByWorkspace(tenant, ws.getId()).size());
        assertEquals(1, roadmaps.listByWorkspace(tenant, ws.getId()).size());
        assertTrue(roadmaps.findLatestActive(tenant, ws.getId()).isPresent());
        assertEquals(1, milestones.listByRoadmap(tenant, roadmap.getId()).size());
        assertEquals(1, recommendations.listByWorkspace(tenant, ws.getId()).size());
        assertEquals(1, actions.listByWorkspace(tenant, ws.getId()).size());
        assertEquals(1, progress.listByWorkspace(tenant, ws.getId()).size());
        assertEquals(1, audits.listByWorkspace(tenant, ws.getId()).size());
        assertFalse(workspaces.listByOwner(tenant, owner).isEmpty());
        assertTrue(workspaces.findActiveByOwner(tenant, owner).isPresent());
    }
}
