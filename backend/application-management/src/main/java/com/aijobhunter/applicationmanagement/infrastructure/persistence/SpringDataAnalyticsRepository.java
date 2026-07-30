package com.aijobhunter.applicationmanagement.infrastructure.persistence;

import com.aijobhunter.applicationmanagement.domain.model.AnalyticsEvent;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAnalyticsRepository extends JpaRepository<AnalyticsEvent, UUID> {
}
