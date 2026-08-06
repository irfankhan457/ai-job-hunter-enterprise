package com.aijobhunter.recruiterintelligence.infrastructure.persistence;

import com.aijobhunter.recruiterintelligence.domain.model.FollowUpReminder;
import com.aijobhunter.recruiterintelligence.domain.model.FollowUpStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataFollowUpRepository extends JpaRepository<FollowUpReminder, UUID> {

    Optional<FollowUpReminder> findByIdAndTenantIdAndRecruiterIdAndDeletedAtIsNull(
            UUID id, UUID tenantId, UUID recruiterId);

    List<FollowUpReminder> findByTenantIdAndRecruiterIdAndDeletedAtIsNullOrderByDueAtAsc(
            UUID tenantId, UUID recruiterId);

    List<FollowUpReminder> findByTenantIdAndOwnerUserIdAndStatusAndDeletedAtIsNullOrderByDueAtAsc(
            UUID tenantId, UUID ownerUserId, FollowUpStatus status);

    long countByTenantIdAndOwnerUserIdAndStatusAndDeletedAtIsNull(
            UUID tenantId, UUID ownerUserId, FollowUpStatus status);
}
