package com.wesleybritovlk.backofficeprocessmanager.infra;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

class SecurityConfigTest {

    private SecurityConfig securityConfig;
    private RSAPublicKey publicKey;
    private RSAPrivateKey privateKey;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(1024);
        KeyPair pair = generator.generateKeyPair();
        publicKey = (RSAPublicKey) pair.getPublic();
        privateKey = (RSAPrivateKey) pair.getPrivate();

        securityConfig = new SecurityConfig(
                new AuthEntryPointFilter(),
                new AccessDeniedFilter(),
                new PublicWhitelistBearerTokenResolver());
        ReflectionTestUtils.setField(securityConfig, "publicKey", publicKey);
        ReflectionTestUtils.setField(securityConfig, "privateKey", privateKey);
    }

    @Test
    void testCorsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = (UrlBasedCorsConfigurationSource) securityConfig
                .corsConfigurationSource();

        CorsConfiguration config = source.getCorsConfigurations().get("/**");
        assertNotNull(config);
        assertTrue(config.getAllowedOriginPatterns().contains("http://localhost:*"));
        assertTrue(config.getAllowedMethods().contains("GET"));
        assertTrue(config.getAllowCredentials());
    }

    @Test
    void testJwtDecoder() {
        JwtDecoder decoder = securityConfig.jwtDecoder();
        assertNotNull(decoder);
    }

    @Test
    void testJwtEncoder() {
        JwtEncoder encoder = securityConfig.jwtEncoder();
        assertNotNull(encoder);
    }

    @Test
    void testJwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = securityConfig.jwtAuthenticationConverter();
        assertNotNull(converter);
    }

    @Test
    void testPasswordEncoder() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        String raw = "secret";
        String encoded = encoder.encode(raw);
        assertTrue(encoder.matches(raw, encoded));
    }

    @Test
    void testSecurityFilterChainBeanCreation() throws Exception {
        HttpSecurity http = org.mockito.Mockito.mock(HttpSecurity.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
        SecurityFilterChain chain = securityConfig.securityFilterChain(http);
        assertNotNull(chain);
    }
}
