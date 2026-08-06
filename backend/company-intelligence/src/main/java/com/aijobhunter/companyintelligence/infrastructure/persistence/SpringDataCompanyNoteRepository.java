package com.aijobhunter.companyintelligence.infrastructure.persistence;

import com.aijobhunter.companyintelligence.domain.model.CompanyNote;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCompanyNoteRepository extends JpaRepository<CompanyNote, UUID> {

    Optional<CompanyNote> findByIdAndTenantIdAndCompanyIdAndDeletedAtIsNull(
            UUID id, UUID tenantId, UUID companyId);

    List<CompanyNote> findByTenantIdAndCompanyIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID companyId);
}
