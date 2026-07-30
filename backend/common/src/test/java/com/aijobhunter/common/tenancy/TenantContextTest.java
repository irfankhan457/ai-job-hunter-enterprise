package com.aijobhunter.common.tenancy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TenantContextTest {

    @AfterEach
    void clear() {
        TenantContext.clear();
    }

    @Test
    void setAndRequireRoundTrip() {
        UUID tenant = UUID.randomUUID();
        UUID user = UUID.randomUUID();
        TenantContext.set(tenant, user);
        assertEquals(tenant, TenantContext.requireTenantId());
        assertEquals(user, TenantContext.requireUserId());
        assertTrue(TenantContext.tenantId().isPresent());
    }

    @Test
    void requireWithoutSetThrows() {
        assertThrows(IllegalStateException.class, TenantContext::requireTenantId);
        assertThrows(IllegalStateException.class, TenantContext::requireUserId);
    }

    @Test
    void clearRemovesContext() {
        TenantContext.set(UUID.randomUUID(), UUID.randomUUID());
        TenantContext.clear();
        assertTrue(TenantContext.tenantId().isEmpty());
        assertTrue(TenantContext.userId().isEmpty());
    }
}
