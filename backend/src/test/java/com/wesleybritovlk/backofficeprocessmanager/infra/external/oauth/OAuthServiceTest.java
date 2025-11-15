package com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OAuthServiceTest {

    private OAuthProvider googleProvider;
    private OAuthProvider microsoftProvider;
    private OAuthServiceImpl service;

    @BeforeEach
    void setUp() {
        googleProvider = mock(OAuthProvider.class);
        microsoftProvider = mock(OAuthProvider.class);

        when(googleProvider.getProvider()).thenReturn(OAuthProvider.Provider.GOOGLE);
        when(microsoftProvider.getProvider()).thenReturn(OAuthProvider.Provider.MICROSOFT);

        service = new OAuthServiceImpl(List.of(googleProvider, microsoftProvider));
    }

    @Test
    void validate_shouldReturnTrueWhenProviderValidates() {
        when(googleProvider.validateAccessToken("token123", "user@test.com")).thenReturn(true);

        boolean result = service.validate(OAuthProvider.Provider.GOOGLE, "token123", "user@test.com");

        assertTrue(result);
        verify(googleProvider).validateAccessToken("token123", "user@test.com");
    }

    @Test
    void validate_shouldReturnFalseWhenProviderFailsValidation() {
        when(microsoftProvider.validateAccessToken("token456", "user@test.com")).thenReturn(false);

        boolean result = service.validate(OAuthProvider.Provider.MICROSOFT, "token456", "user@test.com");

        assertFalse(result);
        verify(microsoftProvider).validateAccessToken("token456", "user@test.com");
    }

    @Test
    void validate_shouldReturnFalseWhenProviderNotFound() {
        boolean result = service.validate(null, "token789", "user@test.com");

        assertFalse(result);
    }
}
