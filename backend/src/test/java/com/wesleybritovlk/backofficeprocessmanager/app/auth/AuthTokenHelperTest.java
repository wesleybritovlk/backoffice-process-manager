package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

class AuthTokenHelperTest {

    private JwtEncoder jwtEncoder;
    private AuthTokenHelperImpl helper;

    @BeforeEach
    void setUp() {
        jwtEncoder = mock(JwtEncoder.class);
        helper = new AuthTokenHelperImpl(jwtEncoder);
    }

    @Test
    void shouldGenerateNewTokenReplacingSensitiveClaims() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("scope", "USER");
        claims.put("sub", "old-sub");
        claims.put("exp", "old-exp");
        claims.put("iat", "old-iat");
        claims.put("jti", "old-jti");

        Jwt fakeJwt = mock(Jwt.class);
        when(fakeJwt.getTokenValue()).thenReturn("fake-token");
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(fakeJwt);

        AuthResponse response = helper.generateToken("user@test.com", claims);

        assertEquals("fake-token", response.accessToken());
        assertEquals(1800L, response.expiresIn());

        ArgumentCaptor<JwtEncoderParameters> captor = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(captor.capture());

        JwtClaimsSet jwtClaims = captor.getValue().getClaims();

        assertEquals("user@test.com", jwtClaims.getSubject());
        assertEquals("USER", jwtClaims.getClaims().get("scope"));
        assertTrue(jwtClaims.getId() != null && !jwtClaims.getId().isEmpty());
        assertTrue(jwtClaims.getIssuedAt() != null);
        assertTrue(jwtClaims.getExpiresAt() != null);
    }
}
