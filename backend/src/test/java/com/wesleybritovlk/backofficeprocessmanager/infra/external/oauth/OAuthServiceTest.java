package com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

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
    void generateUrl_shouldReturnUrlFromProvider() {
        when(googleProvider.generateAuthorizationUrl("http://callback"))
            .thenReturn("http://oauth.google.com");

        String url = service.generateUrl(OAuthProvider.Provider.GOOGLE, "http://callback");

        assertEquals("http://oauth.google.com", url);
        verify(googleProvider).generateAuthorizationUrl("http://callback");
    }

    @Test
    void generateUrl_shouldThrowExceptionWhenProviderIsNull() {
        assertThrows(ResponseStatusException.class,
            () -> service.generateUrl(null, "http://callback"));
    }

    @Test
    void generateUrl_shouldThrowExceptionWhenCallbackUrlIsNull() {
        assertThrows(ResponseStatusException.class,
            () -> service.generateUrl(OAuthProvider.Provider.GOOGLE, null));
    }

    @Test
    void generateUrl_shouldThrowExceptionWhenCallbackUrlIsBlank() {
        assertThrows(ResponseStatusException.class,
            () -> service.generateUrl(OAuthProvider.Provider.GOOGLE, "   "));
    }

    @Test
    void generateUrl_shouldThrowExceptionWhenProviderUnsupported() {
        OAuthServiceImpl customService = new OAuthServiceImpl(List.of(googleProvider));
        assertThrows(ResponseStatusException.class,
            () -> customService.generateUrl(OAuthProvider.Provider.MICROSOFT, "http://callback"));
    }

    @Test
    void getUserInfo_shouldReturnUserInfoFromProvider() {
        OAuthProvider.UserInfo userInfo = new OAuthProvider.UserInfo(
            "id1", "user@test.com", "User Test", "http://avatar", OAuthProvider.Provider.GOOGLE);

        when(googleProvider.getUserInfo("token123")).thenReturn(Optional.of(userInfo));

        Optional<OAuthProvider.UserInfo> result = service.getUserInfo(OAuthProvider.Provider.GOOGLE, "token123");

        assertTrue(result.isPresent());
        assertEquals("user@test.com", result.get().email());
        verify(googleProvider).getUserInfo("token123");
    }

    @Test
    void getUserInfo_shouldThrowExceptionWhenProviderIsNull() {
        assertThrows(ResponseStatusException.class,
            () -> service.getUserInfo(null, "token123"));
    }

    @Test
    void getUserInfo_shouldReturnEmptyWhenProviderUnsupported() {
        OAuthServiceImpl customService = new OAuthServiceImpl(List.of(googleProvider));
        Optional<OAuthProvider.UserInfo> result = customService.getUserInfo(OAuthProvider.Provider.MICROSOFT, "token123");
        assertTrue(result.isEmpty());
    }
}
