package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.InterviewAiAuditEntry;
import com.aijobhunter.interviewintelligence.domain.port.InterviewAiAuditRepositoryPort;
import org.springframework.stereotype.Component;

@Component
public class InterviewAiAuditRepositoryAdapter implements InterviewAiAuditRepositoryPort {

    private final SpringDataInterviewAiAuditRepository audits;

    public InterviewAiAuditRepositoryAdapter(SpringDataInterviewAiAuditRepository audits) {
        this.audits = audits;
    }

    @Override
    public InterviewAiAuditEntry save(InterviewAiAuditEntry entry) {
        return audits.save(entry);
    }
}
