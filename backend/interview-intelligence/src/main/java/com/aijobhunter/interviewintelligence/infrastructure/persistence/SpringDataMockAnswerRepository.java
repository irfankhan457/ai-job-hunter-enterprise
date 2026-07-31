package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.MockAnswer;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataMockAnswerRepository extends JpaRepository<MockAnswer, UUID> {

    List<MockAnswer> findByTenantIdAndSessionIdAndDeletedAtIsNull(UUID tenantId, UUID sessionId);

    List<MockAnswer> findByTenantIdAndSessionIdInAndDeletedAtIsNull(UUID tenantId, Collection<UUID> sessionIds);

    Optional<MockAnswer> findByTenantIdAndMockItemIdAndDeletedAtIsNull(UUID tenantId, UUID mockItemId);
}
