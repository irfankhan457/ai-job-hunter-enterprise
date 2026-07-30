package com.aijobhunter.identity.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.identity.service.OrganizationService;
import com.aijobhunter.identity.web.dto.AddMemberRequest;
import com.aijobhunter.identity.web.dto.MemberResponse;
import com.aijobhunter.identity.web.dto.UpdateMemberRolesRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/org")
@Tag(name = "Organization", description = "Tenant members and roles")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping("/members")
    @PreAuthorize(Roles.HAS_ORG_MEMBER)
    @Operation(summary = "List organization members")
    public List<MemberResponse> listMembers() {
        return organizationService.listMembers(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/members")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Roles.HAS_ORG_ADMIN)
    @Operation(summary = "Add a member (admin; enforces plan member limit)")
    public MemberResponse addMember(@Valid @RequestBody AddMemberRequest request) {
        return organizationService.addMember(SecurityUtils.requirePrincipal(), request);
    }

    @PutMapping("/members/{memberId}/roles")
    @PreAuthorize(Roles.HAS_ORG_ADMIN)
    @Operation(summary = "Update member roles (admin)")
    public MemberResponse updateRoles(
            @PathVariable UUID memberId, @Valid @RequestBody UpdateMemberRolesRequest request) {
        return organizationService.updateRoles(SecurityUtils.requirePrincipal(), memberId, request);
    }
}
