package com.aijobhunter.recruiterintelligence.infrastructure.persistence;

import com.aijobhunter.recruiterintelligence.domain.model.RecruiterNote;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataRecruiterNoteRepository extends JpaRepository<RecruiterNote, UUID> {

    Optional<RecruiterNote> findByIdAndTenantIdAndRecruiterIdAndDeletedAtIsNull(
            UUID id, UUID tenantId, UUID recruiterId);

    List<RecruiterNote> findByTenantIdAndRecruiterIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID recruiterId);
}
