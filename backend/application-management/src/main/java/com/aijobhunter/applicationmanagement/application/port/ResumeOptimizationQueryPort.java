package com.aijobhunter.applicationmanagement.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;
import java.util.UUID;

public interface ResumeOptimizationQueryPort {

    Optional<OptimizationRef> find(UserPrincipal principal, UUID optimizationId);

    record OptimizationRef(UUID id, UUID profileId, UUID jobId, int versionNumber) {
    }
}
