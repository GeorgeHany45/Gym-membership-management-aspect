package com.gym.common.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtUtilTest {

    private static final String SECRET = "test-secret-test-secret-test-secret-123";

    private final JwtUtil jwtUtil = new JwtUtil(SECRET, 60);

    @Test
    void createdTokenIsValidAndKeepsUserAndRole() {
        String token = jwtUtil.createToken(7L, Role.TRAINER);

        TokenClaims claims = jwtUtil.validate(token);

        assertEquals(7L, claims.userId());
        assertEquals(Role.TRAINER, claims.role());
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtUtil.createToken(7L, Role.MEMBER);
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThrows(IllegalArgumentException.class, () -> jwtUtil.validate(tampered));
    }

    @Test
    void expiredTokenIsRejected() {
        String expired = new JwtUtil(SECRET, -1).createToken(7L, Role.MEMBER);

        assertThrows(IllegalArgumentException.class, () -> jwtUtil.validate(expired));
    }

    @Test
    void systemTokenHasSystemRole() {
        TokenClaims claims = jwtUtil.validate(jwtUtil.createSystemToken());

        assertEquals(Role.SYSTEM, claims.role());
    }
}