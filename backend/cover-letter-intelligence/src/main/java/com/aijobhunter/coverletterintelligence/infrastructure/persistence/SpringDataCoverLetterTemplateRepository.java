package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterTemplate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCoverLetterTemplateRepository extends JpaRepository<CoverLetterTemplate, UUID> {

    Optional<CoverLetterTemplate> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<CoverLetterTemplate> findByTenantIdAndDeletedAtIsNullOrderByNameAsc(UUID tenantId);
}
