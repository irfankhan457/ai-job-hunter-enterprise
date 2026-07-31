package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.MockQuestionItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataMockQuestionItemRepository extends JpaRepository<MockQuestionItem, UUID> {

    List<MockQuestionItem> findByTenantIdAndSessionIdAndDeletedAtIsNullOrderByOrdinalAsc(
            UUID tenantId, UUID sessionId);
}
