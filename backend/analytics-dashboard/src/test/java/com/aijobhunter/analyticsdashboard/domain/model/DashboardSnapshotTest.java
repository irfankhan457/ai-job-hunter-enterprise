package com.aijobhunter.analyticsdashboard.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aijobhunter.common.error.ApiException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DashboardSnapshotTest {

    @Test
    void requiresPayload() {
        assertThrows(
                ApiException.class,
                () -> new DashboardSnapshot(
                        null, UUID.randomUUID(), UUID.randomUUID(), "EXECUTIVE", "t", " ", null, null));
    }

    @Test
    void ownership() {
        UUID owner = UUID.randomUUID();
        DashboardSnapshot s = new DashboardSnapshot(
                null, UUID.randomUUID(), owner, "EXECUTIVE", "t", "{}", null, null);
        assertEquals("EXECUTIVE", s.getSnapshotType());
        assertThrows(ApiException.class, () -> s.assertOwnedBy(UUID.randomUUID()));
        s.assertOwnedBy(owner);
    }
}
