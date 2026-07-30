package com.aijobhunter.identity.web.dto;

import com.aijobhunter.identity.domain.UserAccount;
import java.util.Set;
import java.util.UUID;

public record MemberResponse(
        UUID id,
        String email,
        String fullName,
        String status,
        Set<String> roles
) {
    public static MemberResponse from(UserAccount user) {
        return new MemberResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getStatus().name(),
                user.getRoles());
    }
}
