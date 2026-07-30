package com.aijobhunter.identity.web.dto;

import jakarta.validation.constraints.Size;

public record UpdateMeRequest(@Size(min = 2, max = 200) String fullName) {
}
