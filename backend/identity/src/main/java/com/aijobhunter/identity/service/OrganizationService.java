package com.aijobhunter.identity.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.MemberLimitPort;
import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.identity.domain.Tenant;
import com.aijobhunter.identity.domain.UserAccount;
import com.aijobhunter.identity.domain.UserStatus;
import com.aijobhunter.identity.repo.TenantRepository;
import com.aijobhunter.identity.repo.UserAccountRepository;
import com.aijobhunter.identity.web.dto.AddMemberRequest;
import com.aijobhunter.identity.web.dto.MemberResponse;
import com.aijobhunter.identity.web.dto.UpdateMemberRolesRequest;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationService {

    private static final Set<String> ASSIGNABLE_ROLES = Set.of(
            Roles.ORG_ADMIN, Roles.RECRUITER, Roles.CANDIDATE, Roles.MEMBER);

    private final UserAccountRepository userAccountRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final MemberLimitPort memberLimitPort;

    public OrganizationService(
            UserAccountRepository userAccountRepository,
            TenantRepository tenantRepository,
            PasswordEncoder passwordEncoder,
            MemberLimitPort memberLimitPort) {
        this.userAccountRepository = userAccountRepository;
        this.tenantRepository = tenantRepository;
        this.passwordEncoder = passwordEncoder;
        this.memberLimitPort = memberLimitPort;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers(UserPrincipal principal) {
        return userAccountRepository
                .findByTenantIdAndDeletedAtIsNullOrderByCreatedAtAsc(principal.getTenantId())
                .stream()
                .map(MemberResponse::from)
                .toList();
    }

    @Transactional
    public MemberResponse addMember(UserPrincipal principal, AddMemberRequest request) {
        memberLimitPort.assertCanAddMember(principal.getTenantId());

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }

        Set<String> roles = normalizeRoles(request.roles());
        UserAccount member = new UserAccount(
                UUID.randomUUID(),
                principal.getTenantId(),
                email,
                passwordEncoder.encode(request.temporaryPassword()),
                request.fullName().trim(),
                roles);
        member.setStatus(UserStatus.ACTIVE);
        userAccountRepository.save(member);
        return MemberResponse.from(member);
    }

    @Transactional
    public MemberResponse updateRoles(UserPrincipal principal, UUID memberId, UpdateMemberRolesRequest request) {
        UserAccount member = userAccountRepository
                .findByIdAndTenantIdAndDeletedAtIsNull(memberId, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Member not found"));

        if (member.getRoles().contains(Roles.ORG_OWNER) && !request.roles().contains(Roles.ORG_OWNER)) {
            long owners = userAccountRepository
                    .findByTenantIdAndDeletedAtIsNullOrderByCreatedAtAsc(principal.getTenantId())
                    .stream()
                    .filter(u -> u.getRoles().contains(Roles.ORG_OWNER))
                    .count();
            if (owners <= 1) {
                throw ApiException.badRequest("Cannot remove the last organization owner");
            }
        }

        Set<String> roles = normalizeRoles(request.roles());
        if (member.getRoles().contains(Roles.ORG_OWNER)) {
            roles = new java.util.HashSet<>(roles);
            roles.add(Roles.ORG_OWNER);
        }
        member.setRoles(roles);
        return MemberResponse.from(member);
    }

    @Transactional(readOnly = true)
    public Tenant requireActiveTenant(UUID tenantId) {
        Tenant tenant = tenantRepository
                .findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found"));
        if (!tenant.isActive()) {
            throw ApiException.forbidden("Organization is not active");
        }
        return tenant;
    }

    private static Set<String> normalizeRoles(Set<String> requested) {
        if (requested == null || requested.isEmpty()) {
            return Set.of(Roles.MEMBER, Roles.CANDIDATE);
        }
        Set<String> roles = new java.util.HashSet<>();
        for (String role : requested) {
            if (Roles.ORG_OWNER.equals(role) || Roles.PLATFORM_ADMIN.equals(role)) {
                throw ApiException.badRequest("Cannot assign privileged role: " + role);
            }
            if (!ASSIGNABLE_ROLES.contains(role)) {
                throw ApiException.badRequest("Unknown role: " + role);
            }
            roles.add(role);
        }
        roles.add(Roles.MEMBER);
        return roles;
    }
}
