package com.aijobhunter.interviewintelligence.infrastructure.jobs;

import com.aijobhunter.interviewintelligence.application.port.SchedulerLockPort;
import com.aijobhunter.interviewintelligence.domain.model.SchedulerLock;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.SpringDataSchedulerLockRepository;
import java.net.InetAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * DB-backed lease lock for scheduled jobs (works with Postgres and H2).
 * Expired leases can be stolen; concurrent inserts use unique PK + catch.
 */
@Component
public class DbSchedulerLockAdapter implements SchedulerLockPort {

    private static final Logger log = LoggerFactory.getLogger(DbSchedulerLockAdapter.class);

    private final SpringDataSchedulerLockRepository locks;
    private final String instanceId;

    public DbSchedulerLockAdapter(SpringDataSchedulerLockRepository locks) {
        this.locks = locks;
        this.instanceId = resolveInstanceId();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean tryAcquire(String lockName, Duration lease) {
        if (lockName == null || lockName.isBlank()) {
            return false;
        }
        Duration effective = lease == null || lease.isNegative() || lease.isZero()
                ? Duration.ofMinutes(5)
                : lease;
        Instant now = Instant.now();
        Instant until = now.plus(effective);

        Optional<SchedulerLock> existing = locks.findById(lockName);
        if (existing.isEmpty()) {
            try {
                locks.save(new SchedulerLock(lockName, until, instanceId));
                return true;
            } catch (DataIntegrityViolationException e) {
                // concurrent create — fall through to re-read
                existing = locks.findById(lockName);
            }
        }
        if (existing.isEmpty()) {
            return false;
        }
        SchedulerLock row = existing.get();
        Instant lockedUntil = row.getLockedUntil();
        boolean expired = lockedUntil == null || !lockedUntil.isAfter(now);
        boolean ownedByUs = instanceId.equals(row.getLockedBy());
        if (expired || ownedByUs) {
            row.renew(until, instanceId);
            locks.save(row);
            return true;
        }
        log.debug("Scheduler lock {} held by {} until {}", lockName, row.getLockedBy(), lockedUntil);
        return false;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void release(String lockName) {
        if (lockName == null || lockName.isBlank()) {
            return;
        }
        locks.findById(lockName).ifPresent(row -> {
            row.release(instanceId);
            locks.save(row);
        });
    }

    String instanceId() {
        return instanceId;
    }

    private static String resolveInstanceId() {
        try {
            String host = InetAddress.getLocalHost().getHostName();
            return host + "-" + UUID.randomUUID().toString().substring(0, 8);
        } catch (Exception e) {
            return "ii-" + UUID.randomUUID();
        }
    }
}
