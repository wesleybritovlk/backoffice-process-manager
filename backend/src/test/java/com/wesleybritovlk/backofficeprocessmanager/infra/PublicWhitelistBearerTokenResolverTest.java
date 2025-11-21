package com.wesleybritovlk.backofficeprocessmanager.infra;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class PublicWhitelistBearerTokenResolverTest {

    private PublicWhitelistBearerTokenResolver resolver;

    @BeforeEach
    void setUp() {
        resolver = new PublicWhitelistBearerTokenResolver();
    }

    @Test
    void testResolveReturnsNullForWhitelistedPath() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getRequestURI()).thenReturn("/api/v1/auth/login");
        String token = resolver.resolve(request);
        assertNull(token);
    }

    @Test
    void testResolveDelegatesForNonWhitelistedPathWithAuthorizationHeader() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getRequestURI()).thenReturn("/api/v1/secure/data");
        Mockito.when(request.getHeader("Authorization")).thenReturn("Bearer testtoken123");
        String token = resolver.resolve(request);
        assertEquals("testtoken123", token);
    }

    @Test
    void testResolveDelegatesForNonWhitelistedPathWithoutAuthorizationHeader() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getRequestURI()).thenReturn("/api/v1/secure/data");
        Mockito.when(request.getHeader("Authorization")).thenReturn(null);
        String token = resolver.resolve(request);
        assertNull(token);
    }
}
