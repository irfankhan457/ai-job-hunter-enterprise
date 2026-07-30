package com.aijobhunter.identity.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.MemberLimitPort;
import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.identity.domain.RefreshToken;
import com.aijobhunter.identity.domain.Tenant;
import com.aijobhunter.identity.domain.UserAccount;
import com.aijobhunter.identity.repo.RefreshTokenRepository;
import com.aijobhunter.identity.repo.TenantRepository;
import com.aijobhunter.identity.repo.UserAccountRepository;
import com.aijobhunter.identity.security.JwtProperties;
import com.aijobhunter.identity.security.JwtService;
import com.aijobhunter.identity.security.TokenHasher;
import com.aijobhunter.identity.web.dto.AuthResponse;
import com.aijobhunter.identity.web.dto.LoginRequest;
import com.aijobhunter.identity.web.dto.RegisterRequest;
import com.aijobhunter.identity.web.dto.UserResponse;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final TenantRepository tenantRepository;
    private final UserAccountRepository userAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final MemberLimitPort memberLimitPort;

    public AuthService(
            TenantRepository tenantRepository,
            UserAccountRepository userAccountRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties,
            MemberLimitPort memberLimitPort) {
        this.tenantRepository = tenantRepository;
        this.userAccountRepository = userAccountRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.memberLimitPort = memberLimitPort;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String slug = request.organizationSlug().trim().toLowerCase(Locale.ROOT);

        if (!SLUG_PATTERN.matcher(slug).matches()) {
            throw ApiException.badRequest("Organization slug must be lowercase alphanumeric with hyphens");
        }
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        if (tenantRepository.existsBySlug(slug)) {
            throw ApiException.conflict("Organization slug is already taken");
        }

        UUID tenantId = UUID.randomUUID();
        Tenant tenant = new Tenant(tenantId, slug, request.organizationName().trim(), "free");
        tenantRepository.save(tenant);

        UUID userId = UUID.randomUUID();
        UserAccount owner = new UserAccount(
                userId,
                tenantId,
                email,
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                Set.of(Roles.ORG_OWNER, Roles.CANDIDATE, Roles.MEMBER));
        userAccountRepository.save(owner);

        memberLimitPort.onTenantCreated(tenantId, "free");

        return issueTokens(toPrincipal(owner));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UserAccount user = userAccountRepository
                .findByEmailIgnoreCaseAndDeletedAtIsNull(email)
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));

        if (!user.isActive()) {
            throw ApiException.unauthorized("Account is not active");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Invalid email or password");
        }

        Tenant tenant = tenantRepository
                .findById(user.getTenantId())
                .orElseThrow(() -> ApiException.unauthorized("Organization not found"));
        if (!tenant.isActive()) {
            throw ApiException.forbidden("Organization is not active");
        }

        return issueTokens(toPrincipal(user));
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw ApiException.unauthorized("Refresh token is required");
        }
        String hash = TokenHasher.sha256(rawRefreshToken);
        RefreshToken stored = refreshTokenRepository
                .findByTokenHash(hash)
                .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));

        if (!stored.isActive()) {
            throw ApiException.unauthorized("Refresh token is expired or revoked");
        }

        UserAccount user = userAccountRepository
                .findById(stored.getUserId())
                .orElseThrow(() -> ApiException.unauthorized("User not found"));
        if (!user.isActive()) {
            throw ApiException.unauthorized("Account is not active");
        }

        stored.revoke();
        refreshTokenRepository.save(stored);
        return issueTokens(toPrincipal(user));
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(TokenHasher.sha256(rawRefreshToken)).ifPresent(token -> {
            token.revoke();
            refreshTokenRepository.save(token);
        });
    }

    @Transactional(readOnly = true)
    public UserResponse me(UserPrincipal principal) {
        UserAccount user = userAccountRepository
                .findById(principal.getUserId())
                .orElseThrow(() -> ApiException.notFound("User not found"));
        Tenant tenant = tenantRepository
                .findById(user.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Tenant not found"));
        return UserResponse.from(user, tenant);
    }

    @Transactional
    public UserResponse updateMe(UserPrincipal principal, String fullName) {
        UserAccount user = userAccountRepository
                .findById(principal.getUserId())
                .orElseThrow(() -> ApiException.notFound("User not found"));
        if (fullName != null && !fullName.isBlank()) {
            user.setFullName(fullName.trim());
        }
        Tenant tenant = tenantRepository
                .findById(user.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Tenant not found"));
        return UserResponse.from(user, tenant);
    }

    private AuthResponse issueTokens(UserPrincipal principal) {
        String accessToken = jwtService.createAccessToken(principal);
        String rawRefresh = generateRefreshToken();
        Instant expiresAt = Instant.now().plus(jwtProperties.getRefreshTokenDays(), ChronoUnit.DAYS);
        RefreshToken refreshToken = new RefreshToken(
                UUID.randomUUID(),
                principal.getUserId(),
                principal.getTenantId(),
                TokenHasher.sha256(rawRefresh),
                expiresAt);
        refreshTokenRepository.save(refreshToken);

        UserAccount user = userAccountRepository.findById(principal.getUserId()).orElseThrow();
        Tenant tenant = tenantRepository.findById(principal.getTenantId()).orElseThrow();

        return new AuthResponse(
                accessToken,
                rawRefresh,
                "Bearer",
                jwtService.accessTokenTtlSeconds(),
                UserResponse.from(user, tenant));
    }

    private static UserPrincipal toPrincipal(UserAccount user) {
        return new UserPrincipal(
                user.getId(),
                user.getTenantId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.isActive(),
                user.getRoles());
    }

    private static String generateRefreshToken() {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
