package com.aijobhunter.applicationmanagement.domain.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Application status workflow with explicit transition rules.
 */
public enum ApplicationStatus {
    DRAFT,
    SAVED,
    PREPARING,
    APPLIED,
    SCREENING,
    INTERVIEW,
    OFFER,
    ACCEPTED,
    REJECTED,
    WITHDRAWN;

    public boolean canTransitionTo(ApplicationStatus target) {
        if (target == null || this == target) {
            return false;
        }
        return allowedTransitions().contains(target);
    }

    public boolean isTerminal() {
        return this == ACCEPTED || this == REJECTED || this == WITHDRAWN;
    }

    private Set<ApplicationStatus> allowedTransitions() {
        return switch (this) {
            case DRAFT -> EnumSet.of(SAVED, PREPARING, APPLIED, WITHDRAWN);
            case SAVED -> EnumSet.of(PREPARING, APPLIED, WITHDRAWN, REJECTED);
            case PREPARING -> EnumSet.of(APPLIED, SAVED, WITHDRAWN, REJECTED);
            case APPLIED -> EnumSet.of(SCREENING, INTERVIEW, OFFER, REJECTED, WITHDRAWN);
            case SCREENING -> EnumSet.of(INTERVIEW, OFFER, REJECTED, WITHDRAWN);
            case INTERVIEW -> EnumSet.of(OFFER, REJECTED, WITHDRAWN, SCREENING);
            case OFFER -> EnumSet.of(ACCEPTED, REJECTED, WITHDRAWN, INTERVIEW);
            case ACCEPTED, REJECTED, WITHDRAWN -> EnumSet.noneOf(ApplicationStatus.class);
        };
    }
}
