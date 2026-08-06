package com.aijobhunter.aicareercoach.application.port.acl;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.List;

/** ACL port — Interview Intelligence (adapter implemented in a later part). */
public interface InterviewIntelligenceQueryPort {

    List<InterviewPrepSnapshot> listMyPreps(UserPrincipal principal);

    double averageReadiness(UserPrincipal principal);
}
