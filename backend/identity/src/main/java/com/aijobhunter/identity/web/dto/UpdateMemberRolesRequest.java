package com.aijobhunter.identity.web.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record UpdateMemberRolesRequest(@NotEmpty Set<String> roles) {
}
