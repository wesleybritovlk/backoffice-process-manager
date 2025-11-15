package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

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
        AuthRequest request = new AuthRequest("User Test", "user@test.com", "secret123", null, null);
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
        AuthRequest request = new AuthRequest("User Test", "user@test.com", "secret123", null, null);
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
        AuthRequest request = new AuthRequest("User Test", "user@test.com", "secret123", null, null);
        AuthResponse authResponse = new AuthResponse("token789", 1800L);

        when(service.authenticate(request)).thenReturn(authResponse);

        ResponseEntity<Map<String, Object>> response = controller.authenticate(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Success user authentication", response.getBody().get("message"));
        assertEquals(authResponse, response.getBody().get("data"));
        verify(service).authenticate(request);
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
}
