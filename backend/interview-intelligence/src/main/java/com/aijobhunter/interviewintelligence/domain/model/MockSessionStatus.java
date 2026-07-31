package com.aijobhunter.interviewintelligence.domain.model;

/**
 * Mock interview session lifecycle states (Part 7).
 */
public enum MockSessionStatus {
    CREATED,
    READY,
    IN_PROGRESS,
    PAUSED,
    COMPLETED,
    CANCELLED,
    EXPIRED,
    /** @deprecated use {@link #CANCELLED} */
    @Deprecated
    ABANDONED;

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED || this == EXPIRED || this == ABANDONED;
    }

    public boolean isOpen() {
        return this == CREATED || this == READY || this == IN_PROGRESS || this == PAUSED;
    }
}
