package com.aijobhunter.identity.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record AddMemberRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 2, max = 200) String fullName,
        @NotBlank @Size(min = 8, max = 100) String temporaryPassword,
        Set<String> roles
) {
}
