package com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

class OAuthProviderTest {

    private RestTemplate restTemplate;
    private GoogleOAuthProvider googleProvider;
    private MicrosoftOAuthProvider microsoftProvider;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        googleProvider = new GoogleOAuthProvider(restTemplate);
        microsoftProvider = new MicrosoftOAuthProvider(restTemplate);
        ReflectionTestUtils.setField(microsoftProvider, "userInfoUri", "https://graph.microsoft.com/v1.0/me");
    }

    @Test
    void googleProvider_shouldReturnTrueWhenEmailMatches() {
        Map<String, Object> body = Map.of("email", "user@test.com");
        ResponseEntity<Map> response = new ResponseEntity<>(body, HttpStatus.OK);

        when(restTemplate.getForEntity(anyString(), eq(Map.class), anyString())).thenReturn(response);

        boolean result = googleProvider.validateAccessToken("token123", "user@test.com");

        assertTrue(result);
    }

    @Test
    void googleProvider_shouldReturnFalseWhenEmailDoesNotMatch() {
        Map<String, Object> body = Map.of("email", "other@test.com");
        ResponseEntity<Map> response = new ResponseEntity<>(body, HttpStatus.OK);

        when(restTemplate.getForEntity(anyString(), eq(Map.class), anyString())).thenReturn(response);

        boolean result = googleProvider.validateAccessToken("token123", "user@test.com");

        assertFalse(result);
    }

    @Test
    void microsoftProvider_shouldReturnTrueWhenMailMatches() {
        Map<String, Object> body = Map.of("mail", "user@test.com");
        ResponseEntity<Map> response = new ResponseEntity<>(body, HttpStatus.OK);

        when(restTemplate.exchange(anyString(), eq(org.springframework.http.HttpMethod.GET), any(), eq(Map.class)))
                .thenReturn(response);

        boolean result = microsoftProvider.validateAccessToken("token123", "user@test.com");

        assertTrue(result);
    }

    @Test
    void microsoftProvider_shouldReturnFalseWhenMailDoesNotMatch() {
        Map<String, Object> body = Map.of("mail", "other@test.com");
        ResponseEntity<Map> response = new ResponseEntity<>(body, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(org.springframework.http.HttpMethod.GET),
                any(HttpEntity.class),
                eq(Map.class))).thenReturn(response);

        boolean result = microsoftProvider.validateAccessToken("token123", "user@test.com");

        assertFalse(result);
    }
}
