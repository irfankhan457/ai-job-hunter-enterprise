package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.QuestionEnrichment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataQuestionEnrichmentRepository extends JpaRepository<QuestionEnrichment, UUID> {

    Optional<QuestionEnrichment> findByTenantIdAndQuestionIdAndDeletedAtIsNull(UUID tenantId, UUID questionId);

    List<QuestionEnrichment> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByGeneratedAtDesc(
            UUID tenantId, UUID workspaceId);
}
