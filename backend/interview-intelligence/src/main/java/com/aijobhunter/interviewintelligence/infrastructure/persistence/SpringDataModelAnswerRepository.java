package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.ModelAnswer;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataModelAnswerRepository extends JpaRepository<ModelAnswer, UUID> {

    Optional<ModelAnswer> findByTenantIdAndQuestionIdAndDeletedAtIsNull(UUID tenantId, UUID questionId);

    List<ModelAnswer> findByTenantIdAndQuestionIdInAndDeletedAtIsNull(
            UUID tenantId, Collection<UUID> questionIds);
}
