package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.InterviewAiAuditEntry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataInterviewAiAuditRepository extends JpaRepository<InterviewAiAuditEntry, UUID> {
}
