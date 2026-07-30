package com.aijobhunter.candidateintelligence.infrastructure.persistence;

import com.aijobhunter.candidateintelligence.domain.model.IntelligenceAnalysisRecord;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAnalysisRepository extends JpaRepository<IntelligenceAnalysisRecord, UUID> {

    Optional<IntelligenceAnalysisRecord> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);
}
