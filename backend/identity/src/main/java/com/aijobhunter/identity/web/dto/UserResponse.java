package com.aijobhunter.identity.web.dto;

import com.aijobhunter.identity.domain.Tenant;
import com.aijobhunter.identity.domain.UserAccount;
import java.util.Set;
import java.util.UUID;

public record UserResponse(
        UUID id,
        UUID tenantId,
        String email,
        String fullName,
        Set<String> roles,
        String organizationName,
        String organizationSlug,
        String planCode
) {
    public static UserResponse from(UserAccount user, Tenant tenant) {
        return new UserResponse(
                user.getId(),
                user.getTenantId(),
                user.getEmail(),
                user.getFullName(),
                user.getRoles(),
                tenant.getName(),
                tenant.getSlug(),
                tenant.getPlanCode());
    }
}
