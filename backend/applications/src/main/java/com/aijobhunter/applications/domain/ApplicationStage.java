package com.aijobhunter.applications.domain;

import java.util.EnumSet;
import java.util.Set;

public enum ApplicationStage {
    SAVED,
    PREPARING,
    APPLIED,
    INTERVIEW,
    OFFER,
    REJECTED,
    WITHDRAWN;

    public boolean canTransitionTo(ApplicationStage target) {
        if (this == target) {
            return false;
        }
        return allowedTransitions().contains(target);
    }

    private Set<ApplicationStage> allowedTransitions() {
        return switch (this) {
            case SAVED -> EnumSet.of(PREPARING, APPLIED, WITHDRAWN, REJECTED);
            case PREPARING -> EnumSet.of(APPLIED, SAVED, WITHDRAWN, REJECTED);
            case APPLIED -> EnumSet.of(INTERVIEW, OFFER, REJECTED, WITHDRAWN);
            case INTERVIEW -> EnumSet.of(OFFER, REJECTED, WITHDRAWN, APPLIED);
            case OFFER -> EnumSet.of(REJECTED, WITHDRAWN);
            case REJECTED, WITHDRAWN -> EnumSet.noneOf(ApplicationStage.class);
        };
    }
}
