package com.aijobhunter.applicationmanagement.infrastructure.persistence;

import com.aijobhunter.applicationmanagement.domain.model.TimelineEvent;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataTimelineRepository extends JpaRepository<TimelineEvent, UUID> {

    List<TimelineEvent> findByApplicationIdOrderByCreatedAtDesc(UUID applicationId);
}
