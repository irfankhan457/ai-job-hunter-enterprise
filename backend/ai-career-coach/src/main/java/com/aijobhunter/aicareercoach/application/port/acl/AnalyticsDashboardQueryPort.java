package com.aijobhunter.aicareercoach.application.port.acl;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;

/** ACL port — Analytics Dashboard (adapter implemented in a later part). */
public interface AnalyticsDashboardQueryPort {

    Optional<AnalyticsDashboardSnapshot> loadProductivitySignals(UserPrincipal principal);
}
