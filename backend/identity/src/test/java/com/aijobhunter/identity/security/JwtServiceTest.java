package com.aijobhunter.identity.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.UserPrincipal;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("test-secret-key-at-least-32-characters-long");
        properties.setAccessTokenMinutes(15);
        properties.setIssuer("ai-job-hunter-test");
        jwtService = new JwtService(properties);
    }

    @Test
    void createAndParsePreservesClaims() {
        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UserPrincipal principal = new UserPrincipal(
                userId, tenantId, "user@test.com", "hash", true, Set.of(Roles.ORG_OWNER, Roles.CANDIDATE));

        String token = jwtService.createAccessToken(principal);
        UserPrincipal parsed = jwtService.parseAccessToken(token);

        assertEquals(userId, parsed.getUserId());
        assertEquals(tenantId, parsed.getTenantId());
        assertEquals("user@test.com", parsed.getUsername());
        assertTrue(parsed.getRoles().contains(Roles.ORG_OWNER));
        assertEquals(15 * 60, jwtService.accessTokenTtlSeconds());
    }

    @Test
    void rejectsTamperedToken() {
        UserPrincipal principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "a@b.c", "h", true, Set.of(Roles.MEMBER));
        String token = jwtService.createAccessToken(principal) + "x";
        assertThrows(Exception.class, () -> jwtService.parseAccessToken(token));
    }

    @Test
    void requiresLongSecret() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("short");
        assertThrows(IllegalStateException.class, () -> new JwtService(properties));
    }
}
