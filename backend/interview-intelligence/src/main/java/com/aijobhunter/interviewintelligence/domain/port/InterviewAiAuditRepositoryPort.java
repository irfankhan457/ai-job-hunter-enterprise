package com.aijobhunter.interviewintelligence.domain.port;

import com.aijobhunter.interviewintelligence.domain.model.InterviewAiAuditEntry;

public interface InterviewAiAuditRepositoryPort {

    InterviewAiAuditEntry save(InterviewAiAuditEntry entry);
}
