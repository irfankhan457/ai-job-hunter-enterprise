package com.aijobhunter.documentplatform.infrastructure.persistence;

import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataDocumentRepository extends JpaRepository<StoredDocument, UUID> {

    Optional<StoredDocument> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<StoredDocument> findFirstByTenantIdAndChecksumSha256AndDeletedAtIsNullOrderByCreatedAtAsc(
            UUID tenantId, String checksumSha256);
}
