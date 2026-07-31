package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.SchedulerLock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataSchedulerLockRepository extends JpaRepository<SchedulerLock, String> {
}
