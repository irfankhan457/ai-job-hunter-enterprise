package com.aijobhunter.interviewintelligence.infrastructure.jobs;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.interviewintelligence.domain.model.SchedulerLock;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.SpringDataSchedulerLockRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class DbSchedulerLockAdapterTest {

    @Mock
    SpringDataSchedulerLockRepository repository;

    /** Shared in-memory store behind the mock for multi-adapter scenarios. */
    final ConcurrentHashMap<String, SchedulerLock> store = new ConcurrentHashMap<>();

    DbSchedulerLockAdapter adapterA;
    DbSchedulerLockAdapter adapterB;

    @BeforeEach
    void setUp() {
        store.clear();
        Answer<Optional<SchedulerLock>> findAnswer = inv -> Optional.ofNullable(store.get(inv.getArgument(0)));
        Answer<SchedulerLock> saveAnswer = inv -> {
            SchedulerLock entity = inv.getArgument(0);
            store.put(entity.getLockName(), entity);
            return entity;
        };
        lenient().when(repository.findById(any())).thenAnswer(findAnswer);
        lenient().when(repository.save(any(SchedulerLock.class))).thenAnswer(saveAnswer);

        adapterA = new DbSchedulerLockAdapter(repository);
        adapterB = new DbSchedulerLockAdapter(repository);
    }

    @Test
    void firstAcquireWinsSecondBlocked() {
        assertTrue(adapterA.tryAcquire("ii.test", Duration.ofMinutes(5)));
        assertFalse(adapterB.tryAcquire("ii.test", Duration.ofMinutes(5)));
        adapterA.release("ii.test");
        assertTrue(adapterB.tryAcquire("ii.test", Duration.ofMinutes(5)));
    }

    @Test
    void expiredLeaseCanBeStolen() {
        assertTrue(adapterA.tryAcquire("ii.expire", Duration.ofMillis(1)));
        SchedulerLock row = store.get("ii.expire");
        row.renew(Instant.now().minusSeconds(10), row.getLockedBy());
        assertTrue(adapterB.tryAcquire("ii.expire", Duration.ofMinutes(1)));
    }

    @Test
    void concurrentInsertRaceFallsBackToRead() {
        when(repository.findById("ii.race"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(new SchedulerLock(
                        "ii.race", Instant.now().plusSeconds(60), "other-instance")));
        when(repository.save(any(SchedulerLock.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate pk"));

        DbSchedulerLockAdapter adapter = new DbSchedulerLockAdapter(repository);
        assertFalse(adapter.tryAcquire("ii.race", Duration.ofMinutes(1)));
        verify(repository, never()).delete(any());
    }

    @Test
    void releaseOnlyByOwner() {
        assertTrue(adapterA.tryAcquire("ii.own", Duration.ofMinutes(5)));
        adapterB.release("ii.own");
        // still held by A
        assertFalse(adapterB.tryAcquire("ii.own", Duration.ofMinutes(5)));
        adapterA.release("ii.own");
        assertTrue(adapterB.tryAcquire("ii.own", Duration.ofMinutes(5)));
    }
}
