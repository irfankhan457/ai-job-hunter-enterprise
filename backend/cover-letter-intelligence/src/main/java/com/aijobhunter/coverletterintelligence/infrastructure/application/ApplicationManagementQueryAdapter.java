package com.aijobhunter.coverletterintelligence.infrastructure.application;

import com.aijobhunter.applicationmanagement.application.service.ApplicationManagementApplicationService;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationSnapshot;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Application Management → local {@link ApplicationSnapshot}.
 */
@Component("coverLetterApplicationQueryAdapter")
public class ApplicationManagementQueryAdapter implements ApplicationQueryPort {

    private final ApplicationManagementApplicationService applicationService;

    public ApplicationManagementQueryAdapter(ApplicationManagementApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Override
    public Optional<ApplicationSnapshot> findApplication(UserPrincipal principal, UUID applicationId) {
        try {
            var app = applicationService.get(principal, applicationId);
            return Optional.of(new ApplicationSnapshot(
                    app.id(),
                    app.profileId(),
                    app.jobId(),
                    app.status() == null ? null : app.status().name()));
        } catch (ApiException ex) {
            if (ex.getStatus() != null && ex.getStatus().value() == 404) {
                return Optional.empty();
            }
            throw ex;
        }
    }
}
