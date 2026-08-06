package com.aijobhunter.recruiterintelligence.infrastructure.persistence;

import com.aijobhunter.recruiterintelligence.domain.model.CommunicationEvent;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCommunicationRepository extends JpaRepository<CommunicationEvent, UUID> {

    List<CommunicationEvent> findByTenantIdAndRecruiterIdAndDeletedAtIsNullOrderByOccurredAtDesc(
            UUID tenantId, UUID recruiterId);

    long countByTenantIdAndRecruiterIdAndDeletedAtIsNull(UUID tenantId, UUID recruiterId);
}
