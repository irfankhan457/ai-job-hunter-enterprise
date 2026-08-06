package com.aijobhunter.recruiterintelligence.infrastructure.company;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.companyintelligence.application.service.CompanyIntelligenceApplicationService;
import com.aijobhunter.recruiterintelligence.application.port.CompanyQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.CompanySnapshot;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Company Intelligence → local {@link CompanySnapshot}.
 */
@Component("recruiterIntelligenceCompanyQueryAdapter")
public class CompanyIntelligenceQueryAdapter implements CompanyQueryPort {

    private final CompanyIntelligenceApplicationService companyService;

    public CompanyIntelligenceQueryAdapter(CompanyIntelligenceApplicationService companyService) {
        this.companyService = companyService;
    }

    @Override
    public Optional<CompanySnapshot> findCompany(UserPrincipal principal, UUID companyId) {
        try {
            var c = companyService.get(principal, companyId);
            return Optional.of(new CompanySnapshot(c.id(), c.name(), c.domain()));
        } catch (ApiException ex) {
            if (ex.getStatus() != null && ex.getStatus().value() == 404) {
                return Optional.empty();
            }
            throw ex;
        }
    }
}
