package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.LearningProgressEvent;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataLearningProgressEventRepository extends JpaRepository<LearningProgressEvent, UUID> {

    List<LearningProgressEvent> findByTenantIdAndWorkspaceIdOrderByCreatedAtDesc(UUID tenantId, UUID workspaceId);
}
