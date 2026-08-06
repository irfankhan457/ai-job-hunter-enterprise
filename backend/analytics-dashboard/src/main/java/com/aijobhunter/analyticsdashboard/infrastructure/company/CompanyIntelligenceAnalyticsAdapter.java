package com.aijobhunter.analyticsdashboard.infrastructure.company;

import com.aijobhunter.analyticsdashboard.application.port.CompanyAnalyticsPort;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.companyintelligence.application.service.CompanyIntelligenceApplicationService;
import java.util.List;
import org.springframework.stereotype.Component;

@Component("analyticsDashboardCompanyAnalyticsAdapter")
public class CompanyIntelligenceAnalyticsAdapter implements CompanyAnalyticsPort {

    private final CompanyIntelligenceApplicationService companyService;

    public CompanyIntelligenceAnalyticsAdapter(CompanyIntelligenceApplicationService companyService) {
        this.companyService = companyService;
    }

    @Override
    public List<CompanySummary> listCompanies(UserPrincipal principal) {
        return companyService.list(principal, null).stream()
                .map(c -> {
                    boolean hasAi = false;
                    try {
                        var full = companyService.get(principal, c.id());
                        hasAi = full.aiSummary() != null && !full.aiSummary().isBlank();
                    } catch (Exception ignored) {
                        // summary-only list
                    }
                    return new CompanySummary(c.id(), c.name(), c.onWatchlist(), hasAi);
                })
                .toList();
    }

    @Override
    public List<CompanySummary> listWatchlist(UserPrincipal principal) {
        return companyService.listWatchlist(principal).stream()
                .map(c -> new CompanySummary(c.id(), c.name(), true, false))
                .toList();
    }
}
