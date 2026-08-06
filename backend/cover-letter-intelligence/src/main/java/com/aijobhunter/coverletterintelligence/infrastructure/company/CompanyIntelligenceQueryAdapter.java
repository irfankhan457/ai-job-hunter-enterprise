package com.aijobhunter.coverletterintelligence.infrastructure.company;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.companyintelligence.application.port.CompanyRepositoryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanyQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Company Intelligence → local {@link CompanySnapshot}.
 */
@Component("coverLetterCompanyQueryAdapter")
public class CompanyIntelligenceQueryAdapter implements CompanyQueryPort {

    private final CompanyRepositoryPort companyRepositoryPort;

    public CompanyIntelligenceQueryAdapter(CompanyRepositoryPort companyRepositoryPort) {
        this.companyRepositoryPort = companyRepositoryPort;
    }

    @Override
    public Optional<CompanySnapshot> findCompany(UserPrincipal principal, UUID companyId) {
        return companyRepositoryPort
                .findById(principal.getTenantId(), companyId)
                .filter(c -> principal.getUserId().equals(c.getOwnerUserId()) || isElevated(principal))
                .map(c -> new CompanySnapshot(c.getId(), c.getName(), c.getDomain(), c.getIndustry()));
    }

    private static boolean isElevated(UserPrincipal principal) {
        return principal.getRoles().contains("ORG_OWNER")
                || principal.getRoles().contains("ORG_ADMIN")
                || principal.getRoles().contains("RECRUITER")
                || principal.getRoles().contains("PLATFORM_ADMIN");
    }
}
