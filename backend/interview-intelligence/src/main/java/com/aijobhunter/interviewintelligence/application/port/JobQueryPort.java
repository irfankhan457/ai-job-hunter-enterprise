package com.aijobhunter.interviewintelligence.application.port;

import java.util.Optional;
import java.util.UUID;

public interface JobQueryPort {

    Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId);
}
