package com.aijobhunter.interviewintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * DB lease row for multi-instance job coordination (single scheduler execution across replicas).
 */
@Entity(name = "IiSchedulerLock")
@Table(name = "ii_scheduler_locks")
public class SchedulerLock {

    @Id
    @Column(name = "lock_name", length = 64)
    private String lockName;

    @Column(name = "locked_until", nullable = false)
    private Instant lockedUntil;

    @Column(name = "locked_by", nullable = false, length = 128)
    private String lockedBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected SchedulerLock() {
    }

    public SchedulerLock(String lockName, Instant lockedUntil, String lockedBy) {
        this.lockName = lockName;
        this.lockedUntil = lockedUntil;
        this.lockedBy = lockedBy;
        this.updatedAt = Instant.now();
    }

    public void renew(Instant lockedUntil, String lockedBy) {
        this.lockedUntil = lockedUntil;
        this.lockedBy = lockedBy;
        this.updatedAt = Instant.now();
    }

    public void release(String expectedOwner) {
        if (lockedBy != null && lockedBy.equals(expectedOwner)) {
            this.lockedUntil = Instant.EPOCH;
            this.updatedAt = Instant.now();
        }
    }

    public String getLockName() {
        return lockName;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }

    public String getLockedBy() {
        return lockedBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
