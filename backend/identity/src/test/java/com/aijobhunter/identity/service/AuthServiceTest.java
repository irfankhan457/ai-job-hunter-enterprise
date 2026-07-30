package com.aijobhunter.identity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.MemberLimitPort;
import com.aijobhunter.identity.domain.Tenant;
import com.aijobhunter.identity.domain.UserAccount;
import com.aijobhunter.identity.repo.RefreshTokenRepository;
import com.aijobhunter.identity.repo.TenantRepository;
import com.aijobhunter.identity.repo.UserAccountRepository;
import com.aijobhunter.identity.security.JwtProperties;
import com.aijobhunter.identity.security.JwtService;
import com.aijobhunter.identity.web.dto.LoginRequest;
import com.aijobhunter.identity.web.dto.RegisterRequest;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    private TenantRepository tenantRepository;
    private UserAccountRepository userAccountRepository;
    private RefreshTokenRepository refreshTokenRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private MemberLimitPort memberLimitPort;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        tenantRepository = mock(TenantRepository.class);
        userAccountRepository = mock(UserAccountRepository.class);
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        memberLimitPort = mock(MemberLimitPort.class);
        JwtProperties props = new JwtProperties();
        props.setSecret("unit-test-secret-with-at-least-32-chars!!");
        props.setAccessTokenMinutes(15);
        props.setRefreshTokenDays(14);
        props.setIssuer("test");
        authService = new AuthService(
                tenantRepository,
                userAccountRepository,
                refreshTokenRepository,
                passwordEncoder,
                jwtService,
                props,
                memberLimitPort);
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(jwtService.createAccessToken(any())).thenReturn("access");
        when(jwtService.accessTokenTtlSeconds()).thenReturn(900L);
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(tenantRepository.save(any(Tenant.class))).thenAnswer(inv -> {
            Tenant t = inv.getArgument(0);
            when(tenantRepository.findById(t.getId())).thenReturn(Optional.of(t));
            return t;
        });
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(inv -> {
            UserAccount u = inv.getArgument(0);
            when(userAccountRepository.findById(u.getId())).thenReturn(Optional.of(u));
            return u;
        });
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userAccountRepository.existsByEmailIgnoreCase("a@b.com")).thenReturn(true);
        ApiException ex = assertThrows(
                ApiException.class,
                () -> authService.register(new RegisterRequest("Org", "org", "Name", "a@b.com", "SecurePass1!")));
        assertEquals(409, ex.getStatus().value());
        verify(tenantRepository, never()).save(any());
    }

    @Test
    void loginRejectsBadPassword() {
        UUID tenantId = UUID.randomUUID();
        UserAccount user = new UserAccount(
                UUID.randomUUID(), tenantId, "a@b.com", "hash", "Name", Set.of("MEMBER"));
        when(userAccountRepository.findByEmailIgnoreCaseAndDeletedAtIsNull("a@b.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);
        ApiException ex = assertThrows(
                ApiException.class, () -> authService.login(new LoginRequest("a@b.com", "wrong")));
        assertEquals(401, ex.getStatus().value());
    }

    @Test
    void registerCreatesTenantAndOwner() {
        when(userAccountRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(tenantRepository.existsBySlug(anyString())).thenReturn(false);
        var response = authService.register(
                new RegisterRequest("Acme Inc", "acme-inc", "Ada", "ada@acme.test", "SecurePass1!"));
        assertEquals("access", response.accessToken());
        verify(memberLimitPort).onTenantCreated(any(UUID.class), anyString());
        verify(tenantRepository).save(any(Tenant.class));
    }
}
