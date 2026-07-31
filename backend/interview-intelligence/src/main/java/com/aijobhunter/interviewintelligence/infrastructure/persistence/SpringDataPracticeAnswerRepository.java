package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.PracticeAnswer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPracticeAnswerRepository extends JpaRepository<PracticeAnswer, UUID> {

    Optional<PracticeAnswer> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<PracticeAnswer> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID workspaceId);

    List<PracticeAnswer> findByTenantIdAndQuestionIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID questionId);

    List<PracticeAnswer> findByTenantIdAndQuestionIdAndAuthorUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID questionId, UUID authorUserId);
}
