package com.aijobhunter.recruiterintelligence.infrastructure.persistence;

import com.aijobhunter.recruiterintelligence.domain.model.RecruiterApplicationLink;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataRecruiterApplicationLinkRepository
        extends JpaRepository<RecruiterApplicationLink, UUID> {

    Optional<RecruiterApplicationLink> findByTenantIdAndRecruiterIdAndApplicationId(
            UUID tenantId, UUID recruiterId, UUID applicationId);

    List<RecruiterApplicationLink> findByTenantIdAndRecruiterIdOrderByCreatedAtDesc(
            UUID tenantId, UUID recruiterId);

    void deleteByTenantIdAndRecruiterIdAndApplicationId(UUID tenantId, UUID recruiterId, UUID applicationId);
}
