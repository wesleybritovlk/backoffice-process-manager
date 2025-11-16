package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider;

class AuthControllerTest {

    private AuthService service;
    private AuthControllerImpl controller;

    @BeforeEach
    void setUp() {
        service = mock(AuthService.class);
        controller = new AuthControllerImpl(service);
    }

    @Test
    void shouldLoginAndReturnOkResponse() {
        AuthRequest.SignUp request = new AuthRequest.SignUp(
                "User Test",
                "user@test.com",
                "secret123",
                null,
                null);
        AuthResponse authResponse = new AuthResponse("token123", 1800L);

        when(service.login(request)).thenReturn(authResponse);

        ResponseEntity<Map<String, Object>> response = controller.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success user login", response.getBody().get("message"));
        assertEquals(authResponse, response.getBody().get("data"));
        verify(service).login(request);
    }

    @Test
    void shouldRegisterAndReturnCreatedResponse() {
        AuthRequest.SignUp request = new AuthRequest.SignUp(
                "User Test",
                "user@test.com",
                "secret123",
                null,
                null);
        AuthResponse authResponse = new AuthResponse("token456", 1800L);

        when(service.register(request)).thenReturn(authResponse);

        ResponseEntity<Map<String, Object>> response = controller.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Success user registration", response.getBody().get("message"));
        assertEquals(authResponse, response.getBody().get("data"));
        verify(service).register(request);
    }

    @Test
    void shouldAuthenticateAndReturnOkResponse() {
        AuthRequest.Social request = new AuthRequest.Social(
                OAuthProvider.Provider.GOOGLE,
                "social-token-123");
        AuthResponse authResponse = new AuthResponse("token789", 1800L);

        when(service.socialAuthenticate(request)).thenReturn(authResponse);

        ResponseEntity<Map<String, Object>> response = controller.socialAuthenticate(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success user authentication", response.getBody().get("message"));
        assertEquals(authResponse, response.getBody().get("data"));
        verify(service).socialAuthenticate(request);
    }

    @Test
    void shouldRefreshAndReturnOkResponse() {
        JwtAuthenticationToken authentication = mock(JwtAuthenticationToken.class);
        AuthResponse authResponse = new AuthResponse("token999", 1800L);

        when(service.refresh(authentication)).thenReturn(authResponse);

        ResponseEntity<Map<String, Object>> response = controller.refresh(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(authResponse, response.getBody().get("data"));
        verify(service).refresh(authentication);
    }

    @Test
    void shouldGenerateSocialUrlAndReturnOkResponse() {
        String callbackUrl = "http://localhost:8080/callback";
        String expectedUrl = "https://oauth.provider.com?client_id=abc&redirect_uri=http://localhost:8080/callback";

        when(service.socialUrl(OAuthProvider.Provider.GOOGLE, callbackUrl)).thenReturn(expectedUrl);

        ResponseEntity<Map<String, Object>> response = controller.socialUrl(OAuthProvider.Provider.GOOGLE, callbackUrl);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedUrl, response.getBody().get("data"));
        verify(service).socialUrl(OAuthProvider.Provider.GOOGLE, callbackUrl);
    }

}
