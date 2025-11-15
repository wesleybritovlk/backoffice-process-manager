package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse;
import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider;
import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthService;

class AuthServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthTokenHelper tokenHelper;
    @Mock
    private OAuthService oauthService;
    @Mock
    private UserPolicy userPolicy;
    @Mock
    private AuthMapper mapper;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void login_withValidPassword_shouldReturnToken() {
        var request = new AuthRequest("John Doe", "john@example.com", "password123", null, null);
        var auth = new UserResponse.Auth("john@example.com", "encodedPass");

        when(userPolicy.getAuth("john@example.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches("password123", "encodedPass")).thenReturn(true);
        when(tokenHelper.generateToken(eq("john@example.com"), anyMap()))
            .thenReturn(new AuthResponse("token123", 1800L));

        var response = authService.login(request);

        assertEquals("token123", response.accessToken());
    }

    @Test
    void login_withInvalidPassword_shouldThrowUnauthorized() {
        var request = new AuthRequest("John Doe", "john@example.com", "wrongPass", null, null);
        var auth = new UserResponse.Auth("john@example.com", "encodedPass");

        when(userPolicy.getAuth("john@example.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches("wrongPass", "encodedPass")).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> authService.login(request));
    }

    @Test
    void register_withValidData_shouldReturnToken() {
        var request = new AuthRequest("John Doe", "john@example.com", "password123", null, null);
        var userReq = new com.wesleybritovlk.backofficeprocessmanager.app.user.UserRequest.Auth(
                "john@example.com", "encodedPass", "John Doe", null);
        var auth = new UserResponse.Auth("john@example.com", "encodedPass");

        when(passwordEncoder.encode("password123")).thenReturn("encodedPass");
        when(mapper.toUserRequest(request, "encodedPass")).thenReturn(userReq);
        when(userPolicy.createAuth(userReq)).thenReturn(auth);
        when(tokenHelper.generateToken(eq("john@example.com"), anyMap()))
            .thenReturn(new AuthResponse("token123", 1800L));

        var response = authService.register(request);

        assertEquals("token123", response.accessToken());
    }

    @Test
    void authenticate_withValidProvider_shouldLoginIfUserExists() {
        var request = new AuthRequest("John Doe", "john@example.com", "token", null, OAuthProvider.Provider.GOOGLE);
        var auth = new UserResponse.Auth("john@example.com", "encodedPass");

        when(oauthService.validate(OAuthProvider.Provider.GOOGLE, "token", "john@example.com")).thenReturn(true);
        when(userPolicy.getAuth("john@example.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(tokenHelper.generateToken(eq("john@example.com"), anyMap()))
            .thenReturn(new AuthResponse("token123", 1800L));

        var response = authService.authenticate(request);

        assertEquals("token123", response.accessToken());
    }

    @Test
    void refresh_withValidToken_shouldReturnNewToken() {
        var jwt = Jwt.withTokenValue("jwt")
                .header("alg", "HS256")
                .claim("scope", "USER")
                .subject("john@example.com")
                .build();
        var authentication = new JwtAuthenticationToken(jwt);

        var auth = new UserResponse.Auth("john@example.com", "encodedPass");
        when(userPolicy.getAuth("john@example.com")).thenReturn(Optional.of(auth));
        when(tokenHelper.generateToken(eq("john@example.com"), anyMap()))
            .thenReturn(new AuthResponse("newToken", 1800L));

        var response = authService.refresh(authentication);

        assertEquals("newToken", response.accessToken());
    }
}
