package com.aijobhunter.recruiterintelligence.infrastructure.persistence;

import com.aijobhunter.recruiterintelligence.domain.model.FavoriteRecruiter;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataFavoriteRepository extends JpaRepository<FavoriteRecruiter, UUID> {

    boolean existsByTenantIdAndOwnerUserIdAndRecruiterId(UUID tenantId, UUID ownerUserId, UUID recruiterId);

    void deleteByTenantIdAndOwnerUserIdAndRecruiterId(UUID tenantId, UUID ownerUserId, UUID recruiterId);

    List<FavoriteRecruiter> findByTenantIdAndOwnerUserIdOrderByCreatedAtDesc(UUID tenantId, UUID ownerUserId);

    long countByTenantIdAndOwnerUserId(UUID tenantId, UUID ownerUserId);
}
