package com.aijobhunter.identity.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 2, max = 200) String organizationName,
        @NotBlank @Size(min = 2, max = 64) String organizationSlug,
        @NotBlank @Size(min = 2, max = 200) String fullName,
        @NotBlank @Email @Size(max = 320) String email,
        @NotBlank @Size(min = 8, max = 100) String password
) {
}
