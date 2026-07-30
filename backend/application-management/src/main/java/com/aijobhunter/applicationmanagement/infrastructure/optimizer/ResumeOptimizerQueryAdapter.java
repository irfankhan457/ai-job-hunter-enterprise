package com.aijobhunter.applicationmanagement.infrastructure.optimizer;

import com.aijobhunter.applicationmanagement.application.port.ResumeOptimizationQueryPort;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizationResponse;
import com.aijobhunter.resumeoptimizer.application.service.ResumeOptimizerApplicationService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component("applicationManagementResumeOptimizerQueryAdapter")
public class ResumeOptimizerQueryAdapter implements ResumeOptimizationQueryPort {

    private final ResumeOptimizerApplicationService optimizerService;

    public ResumeOptimizerQueryAdapter(ResumeOptimizerApplicationService optimizerService) {
        this.optimizerService = optimizerService;
    }

    @Override
    public Optional<OptimizationRef> find(UserPrincipal principal, UUID optimizationId) {
        try {
            OptimizationResponse response = optimizerService.get(principal, optimizationId);
            return Optional.of(new OptimizationRef(
                    response.optimizationId(),
                    response.profileId(),
                    response.jobId(),
                    response.versionNumber()));
        } catch (ApiException e) {
            if (e.getStatus().value() == 404) {
                return Optional.empty();
            }
            throw e;
        }
    }
}
