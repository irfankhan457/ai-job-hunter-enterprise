package com.aijobhunter.identity.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class TokenHasherTest {

    @Test
    void sha256IsDeterministic() {
        assertEquals(TokenHasher.sha256("abc"), TokenHasher.sha256("abc"));
        assertNotEquals(TokenHasher.sha256("abc"), TokenHasher.sha256("abd"));
        assertEquals(64, TokenHasher.sha256("token").length());
    }
}
