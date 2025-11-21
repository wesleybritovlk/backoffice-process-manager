package com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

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
                ReflectionTestUtils.setField(googleProvider, "clientId", "test-client-id");
                ReflectionTestUtils.setField(googleProvider, "authorizationUri",
                                "https://accounts.google.com/o/oauth2/v2/auth");
                ReflectionTestUtils.setField(googleProvider, "scopes", "email profile");
                ReflectionTestUtils.setField(googleProvider, "userInfoUri",
                                "https://openidconnect.googleapis.com/v1/userinfo");
                microsoftProvider = new MicrosoftOAuthProvider(restTemplate);
                ReflectionTestUtils.setField(microsoftProvider, "clientId", "ms-client-id");
                ReflectionTestUtils.setField(microsoftProvider, "authorizationUri",
                                "https://login.microsoftonline.com/common/oauth2/v2.0/authorize");
                ReflectionTestUtils.setField(microsoftProvider, "scopes", "User.Read");
                ReflectionTestUtils.setField(microsoftProvider, "userInfoUri",
                                "https://graph.microsoft.com/v1.0/me");
                ReflectionTestUtils.setField(microsoftProvider, "userInfoUri", "https://graph.microsoft.com/v1.0/me");
        }

        @Test
        void googleProvider_shouldReturnUserInfo() {
                Map<String, Object> body = Map.of(
                                "sub", "id1",
                                "email", "user@test.com",
                                "name", "User Test",
                                "picture", "http://avatar");
                ResponseEntity<Map> response = new ResponseEntity<>(body, HttpStatus.OK);

                when(restTemplate.getForEntity(anyString(), eq(Map.class), anyString())).thenReturn(response);

                Optional<OAuthProvider.UserInfo> result = googleProvider.getUserInfo("token123");

                assertTrue(result.isPresent());
                assertEquals("user@test.com", result.get().email());
                assertEquals("http://avatar", result.get().avatarUrl());
        }

        @Test
        void googleProvider_shouldReturnEmptyOnError() {
                when(restTemplate.getForEntity(anyString(), eq(Map.class), anyString()))
                                .thenThrow(new RuntimeException("error"));

                Optional<OAuthProvider.UserInfo> result = googleProvider.getUserInfo("token123");

                assertTrue(result.isEmpty());
        }

        @Test
        void googleProvider_testGetProviderReturns() {
                assertEquals(OAuthProvider.Provider.GOOGLE, googleProvider.getProvider());
        }

        @Test
        void googleProvider_testGenerateAuthorizationUrl() {
                String callbackUrl = "http://localhost:8080/callback";
                String url = googleProvider.generateAuthorizationUrl(callbackUrl);

                String encodedRedirect = URLEncoder.encode(callbackUrl, StandardCharsets.UTF_8);
                String encodedScopes = URLEncoder.encode("email profile", StandardCharsets.UTF_8);

                assertTrue(url.startsWith("https://accounts.google.com/o/oauth2/v2/auth"));
                assertTrue(url.contains("client_id=test-client-id"));
                assertTrue(url.contains("redirect_uri=" + encodedRedirect));
                assertTrue(url.contains("response_type=token"));
                assertTrue(url.contains("scope=" + encodedScopes));
        }

        @Test
        void microsoftProvider_shouldReturnUserInfoWithPhoto() {
                Map<String, Object> body = Map.of(
                                "id", "id2",
                                "mail", "user@test.com",
                                "displayName", "User Test");
                ResponseEntity<Map> response = new ResponseEntity<>(body, HttpStatus.OK);

                byte[] photoBytes = new byte[] { 1, 2, 3 };
                ResponseEntity<byte[]> photoResponse = new ResponseEntity<>(photoBytes, HttpStatus.OK);

                when(restTemplate.exchange(eq("https://graph.microsoft.com/v1.0/me"),
                                eq(org.springframework.http.HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                                .thenReturn(response);
                when(restTemplate.exchange(eq("https://graph.microsoft.com/v1.0/me/photo/$value"),
                                eq(org.springframework.http.HttpMethod.GET), any(HttpEntity.class), eq(byte[].class)))
                                .thenReturn(photoResponse);

                Optional<OAuthProvider.UserInfo> result = microsoftProvider.getUserInfo("token123");

                assertTrue(result.isPresent());
                assertEquals("user@test.com", result.get().email());
                assertTrue(result.get().avatarUrl().startsWith("data:image/jpeg;base64,"));
        }

        @Test
        void microsoftProvider_shouldReturnUserInfoWithoutPhoto() {
                Map<String, Object> body = Map.of(
                                "id", "id3",
                                "userPrincipalName", "user@test.com",
                                "displayName", "User Test");
                ResponseEntity<Map> response = new ResponseEntity<>(body, HttpStatus.OK);

                when(restTemplate.exchange(eq("https://graph.microsoft.com/v1.0/me"),
                                eq(org.springframework.http.HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                                .thenReturn(response);
                when(restTemplate.exchange(eq("https://graph.microsoft.com/v1.0/me/photo/$value"),
                                eq(org.springframework.http.HttpMethod.GET), any(HttpEntity.class), eq(byte[].class)))
                                .thenThrow(new RuntimeException("no photo"));

                Optional<OAuthProvider.UserInfo> result = microsoftProvider.getUserInfo("token123");

                assertTrue(result.isPresent());
                assertEquals("user@test.com", result.get().email());
                assertNull(result.get().avatarUrl());
        }

        @Test
        void microsoftProvider_shouldReturnEmptyOnError() {
                when(restTemplate.exchange(eq("https://graph.microsoft.com/v1.0/me"),
                                eq(org.springframework.http.HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                                .thenThrow(new RuntimeException("error"));

                Optional<OAuthProvider.UserInfo> result = microsoftProvider.getUserInfo("token123");

                assertTrue(result.isEmpty());
        }

        @Test
        void microsoftProvider_testGetProvider() {
                assertEquals(OAuthProvider.Provider.MICROSOFT, microsoftProvider.getProvider());
        }

        @Test
        void microsoftProvider_testGenerateAuthorizationUrl() {
                String callbackUrl = "http://localhost:8080/callback";
                String url = microsoftProvider.generateAuthorizationUrl(callbackUrl);

                String encodedRedirect = URLEncoder.encode(callbackUrl, StandardCharsets.UTF_8);
                String encodedScopes = URLEncoder.encode("User.Read", StandardCharsets.UTF_8);

                assertTrue(url.startsWith("https://login.microsoftonline.com/common/oauth2/v2.0/authorize"));
                assertTrue(url.contains("client_id=ms-client-id"));
                assertTrue(url.contains("redirect_uri=" + encodedRedirect));
                assertTrue(url.contains("response_type=token"));
                assertTrue(url.contains("scope=" + encodedScopes));
        }
}
