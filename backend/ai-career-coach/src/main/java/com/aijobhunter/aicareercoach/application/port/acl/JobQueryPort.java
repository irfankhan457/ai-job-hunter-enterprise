package com.aijobhunter.aicareercoach.application.port.acl;

import java.util.Optional;
import java.util.UUID;

/** ACL port — Job Intelligence (adapter implemented in a later part). */
public interface JobQueryPort {

    Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId);

    long countActiveJobs(UUID tenantId);
}
