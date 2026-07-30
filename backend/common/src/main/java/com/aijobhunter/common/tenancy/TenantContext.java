package com.aijobhunter.common.tenancy;

import java.util.Optional;
import java.util.UUID;

/**
 * Request-scoped tenant holder. Populated by security filters after JWT validation.
 * Always clear in a finally block (filter) to avoid thread-pool leakage.
 */
public final class TenantContext {

    private static final ThreadLocal<UUID> TENANT_ID = new ThreadLocal<>();
    private static final ThreadLocal<UUID> USER_ID = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID tenantId, UUID userId) {
        TENANT_ID.set(tenantId);
        USER_ID.set(userId);
    }

    public static UUID requireTenantId() {
        UUID id = TENANT_ID.get();
        if (id == null) {
            throw new IllegalStateException("Tenant context is not set for this thread");
        }
        return id;
    }

    public static Optional<UUID> tenantId() {
        return Optional.ofNullable(TENANT_ID.get());
    }

    public static UUID requireUserId() {
        UUID id = USER_ID.get();
        if (id == null) {
            throw new IllegalStateException("User context is not set for this thread");
        }
        return id;
    }

    public static Optional<UUID> userId() {
        return Optional.ofNullable(USER_ID.get());
    }

    public static void clear() {
        TENANT_ID.remove();
        USER_ID.remove();
    }
}
