package com.aijobhunter.agent.tools.domain;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;

/**
 * Permission model for tool invocation (caller must satisfy required scopes).
 */
public final class ToolPermission {

    private final Set<String> requiredScopes;
    private final boolean allowAnonymous;

    public ToolPermission(Set<String> requiredScopes, boolean allowAnonymous) {
        this.requiredScopes =
                requiredScopes == null ? Set.of() : Collections.unmodifiableSet(Set.copyOf(requiredScopes));
        this.allowAnonymous = allowAnonymous;
    }

    public static ToolPermission open() {
        return new ToolPermission(Set.of(), true);
    }

    public static ToolPermission require(String... scopes) {
        return new ToolPermission(Set.of(scopes), false);
    }

    public Set<String> requiredScopes() {
        return requiredScopes;
    }

    public boolean allowAnonymous() {
        return allowAnonymous;
    }

    public boolean isAllowed(Set<String> grantedScopes) {
        if (allowAnonymous && requiredScopes.isEmpty()) {
            return true;
        }
        Set<String> granted = grantedScopes == null ? Set.of() : grantedScopes;
        return granted.containsAll(requiredScopes);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ToolPermission that)) {
            return false;
        }
        return allowAnonymous == that.allowAnonymous && requiredScopes.equals(that.requiredScopes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(requiredScopes, allowAnonymous);
    }
}
