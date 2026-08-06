package com.aijobhunter.aicareercoach.infrastructure.interview;

import com.aijobhunter.aicareercoach.application.port.acl.InterviewIntelligenceQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewPrepSnapshot;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceApplicationService;
import java.util.List;
import org.springframework.stereotype.Component;

@Component("aiCareerCoachInterviewIntelligenceQueryAdapter")
public class InterviewIntelligenceQueryAdapter implements InterviewIntelligenceQueryPort {

    private final InterviewIntelligenceApplicationService interviewService;

    public InterviewIntelligenceQueryAdapter(InterviewIntelligenceApplicationService interviewService) {
        this.interviewService = interviewService;
    }

    @Override
    public List<InterviewPrepSnapshot> listMyPreps(UserPrincipal principal) {
        return interviewService.listPrep(principal).stream()
                .map(p -> new InterviewPrepSnapshot(
                        p.id(),
                        p.profileId(),
                        p.jobId(),
                        p.readinessScore(),
                        p.status() == null ? null : p.status().name()))
                .toList();
    }

    @Override
    public double averageReadiness(UserPrincipal principal) {
        List<InterviewPrepSnapshot> preps = listMyPreps(principal);
        if (preps.isEmpty()) {
            return 0;
        }
        return Math.round(
                        preps.stream().mapToDouble(InterviewPrepSnapshot::readinessScore).average().orElse(0)
                                * 1000.0)
                / 1000.0;
    }
}
