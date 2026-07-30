package com.aijobhunter.applicationmanagement.application.workflow;

import com.aijobhunter.applicationmanagement.domain.model.ApplicationStatus;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Status workflow helper (mirrors domain transition rules for validation/UI).
 */
@Component
public class ApplicationStatusWorkflow {

    public boolean canTransition(ApplicationStatus from, ApplicationStatus to) {
        return from != null && from.canTransitionTo(to);
    }

    public Set<ApplicationStatus> allowedTargets(ApplicationStatus from) {
        if (from == null) {
            return EnumSet.noneOf(ApplicationStatus.class);
        }
        Set<ApplicationStatus> allowed = EnumSet.noneOf(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) {
            if (from.canTransitionTo(s)) {
                allowed.add(s);
            }
        }
        return allowed;
    }

    public boolean isTerminal(ApplicationStatus status) {
        return status != null && status.isTerminal();
    }
}
