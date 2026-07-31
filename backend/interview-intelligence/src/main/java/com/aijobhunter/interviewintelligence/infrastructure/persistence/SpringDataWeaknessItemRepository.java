package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.WeaknessItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataWeaknessItemRepository extends JpaRepository<WeaknessItem, UUID> {

    List<WeaknessItem> findByTenantIdAndWorkspaceIdAndDeletedAtIsNull(UUID tenantId, UUID workspaceId);
}
