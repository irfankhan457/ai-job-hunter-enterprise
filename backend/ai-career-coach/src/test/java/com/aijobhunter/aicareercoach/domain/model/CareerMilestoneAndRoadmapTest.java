package com.aijobhunter.aicareercoach.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aicareercoach.domain.event.CareerMilestoneCompleted;
import com.aijobhunter.aicareercoach.domain.event.CareerRoadmapGenerated;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CareerMilestoneAndRoadmapTest {

    @Test
    void roadmapGeneratedEvent() {
        UUID tenant = UUID.randomUUID();
        UUID workspace = UUID.randomUUID();
        CareerRoadmap roadmap = new CareerRoadmap(null, tenant, workspace, "Q3 Roadmap", 1);
        roadmap.markGenerated("Summary", "stub", "career.roadmap", "1.0.0");
        assertEquals(RoadmapStatus.GENERATED, roadmap.getStatus());
        assertTrue(roadmap.peekDomainEvents().stream().anyMatch(e -> e instanceof CareerRoadmapGenerated));
    }

    @Test
    void milestoneCompleteEvent() {
        UUID tenant = UUID.randomUUID();
        UUID workspace = UUID.randomUUID();
        UUID roadmap = UUID.randomUUID();
        CareerMilestone m = new CareerMilestone(null, tenant, roadmap, workspace, "Learn Kafka", 1);
        m.complete();
        assertEquals(MilestoneStatus.COMPLETED, m.getStatus());
        assertTrue(m.peekDomainEvents().stream().anyMatch(e -> e instanceof CareerMilestoneCompleted));
    }
}
