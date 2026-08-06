package com.aijobhunter.analyticsdashboard.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.List;
import java.util.UUID;

public interface CompanyAnalyticsPort {

    record CompanySummary(UUID id, String name, boolean onWatchlist, boolean hasAiSummary) {
    }

    List<CompanySummary> listCompanies(UserPrincipal principal);

    List<CompanySummary> listWatchlist(UserPrincipal principal);
}
