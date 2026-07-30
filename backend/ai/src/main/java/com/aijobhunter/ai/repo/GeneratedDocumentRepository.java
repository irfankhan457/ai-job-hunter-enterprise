package com.aijobhunter.ai.repo;

import com.aijobhunter.ai.domain.DocumentType;
import com.aijobhunter.ai.domain.GeneratedDocument;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface GeneratedDocumentRepository extends JpaRepository<GeneratedDocument, UUID> {

    List<GeneratedDocument> findByTenantIdAndUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID userId);

    Optional<GeneratedDocument> findByIdAndTenantIdAndUserIdAndDeletedAtIsNull(
            UUID id, UUID tenantId, UUID userId);

    @Query("""
            select coalesce(max(d.version), 0) from GeneratedDocument d
            where d.tenantId = :tenantId and d.profileId = :profileId
              and d.type = :type and d.jobId = :jobId and d.deletedAt is null
            """)
    int findMaxVersionForJob(UUID tenantId, UUID profileId, DocumentType type, UUID jobId);

    @Query("""
            select coalesce(max(d.version), 0) from GeneratedDocument d
            where d.tenantId = :tenantId and d.profileId = :profileId
              and d.type = :type and d.jobId is null and d.deletedAt is null
            """)
    int findMaxVersionWithoutJob(UUID tenantId, UUID profileId, DocumentType type);
}
