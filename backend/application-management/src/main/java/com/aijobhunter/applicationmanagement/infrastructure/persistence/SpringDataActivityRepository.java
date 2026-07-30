package com.aijobhunter.applicationmanagement.infrastructure.persistence;

import com.aijobhunter.applicationmanagement.domain.model.ActivityEntry;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataActivityRepository extends JpaRepository<ActivityEntry, UUID> {

    List<ActivityEntry> findByApplicationIdOrderByCreatedAtDesc(UUID applicationId);
}
