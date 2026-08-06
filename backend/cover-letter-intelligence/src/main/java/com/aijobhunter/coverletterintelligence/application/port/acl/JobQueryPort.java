package com.aijobhunter.coverletterintelligence.application.port.acl;

import java.util.Optional;
import java.util.UUID;

/** ACL port — Job Intelligence (adapter in a later part). */
public interface JobQueryPort {

    Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId);
}
