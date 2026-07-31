package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.InterviewQuestion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataInterviewQuestionRepository extends JpaRepository<InterviewQuestion, UUID> {

    Optional<InterviewQuestion> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<InterviewQuestion> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByRankOrderAsc(
            UUID tenantId, UUID workspaceId);
}
