package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.domain.model.CareerActionItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCareerActionItemRepository extends JpaRepository<CareerActionItem, UUID> {

    Optional<CareerActionItem> findByIdAndTenantIdAndWorkspaceIdAndDeletedAtIsNull(
            UUID id, UUID tenantId, UUID workspaceId);

    List<CareerActionItem> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByOrdinalAsc(
            UUID tenantId, UUID workspaceId);
}
