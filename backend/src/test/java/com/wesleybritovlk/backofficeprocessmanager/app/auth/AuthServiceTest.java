package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserRequest;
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
        var request = new AuthRequest.SignUp("User Test", "user@test.com", "password123", null, null);
        var auth = new UserResponse.Auth("user@test.com", "encodedPass");

        when(userPolicy.getAuth("user@test.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches("password123", "encodedPass")).thenReturn(true);
        when(tokenHelper.generateToken(eq("user@test.com"), anyMap()))
                .thenReturn(new AuthResponse("token123", 1800L));

        var response = authService.login(request);

        assertEquals("token123", response.accessToken());
    }

    @Test
    void login_withInvalidPassword_shouldThrowUnauthorized() {
        var request = new AuthRequest.SignUp("User Test", "user@test.com", "wrongPass", null, null);
        var auth = new UserResponse.Auth("user@test.com", "encodedPass");

        when(userPolicy.getAuth("user@test.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches("wrongPass", "encodedPass")).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> authService.login(request));
    }

    @Test
    void register_withValidData_shouldReturnToken() {
        var request = new AuthRequest.SignUp("User Test", "user@test.com", "password123", null, null);
        var userReq = new UserRequest.Auth(
                "user@test.com", "encodedPass", "User Test", null);
        var auth = new UserResponse.Auth("user@test.com", "encodedPass");

        when(passwordEncoder.encode("password123")).thenReturn("encodedPass");
        when(mapper.toUserRequest(request, "encodedPass")).thenReturn(userReq);
        when(userPolicy.createAuth(userReq)).thenReturn(auth);
        when(tokenHelper.generateToken(eq("user@test.com"), anyMap()))
                .thenReturn(new AuthResponse("token123", 1800L));

        var response = authService.register(request);

        assertEquals("token123", response.accessToken());
    }

    @Test
    void register_withoutFullName_shouldThrowBadRequest() {
        var request = new AuthRequest.SignUp(null, "user@test.com", "password123", null, null);
        assertThrows(ResponseStatusException.class, () -> authService.register(request));
    }

    @Test
    void socialUrl_shouldReturnGeneratedUrl() {
        when(oauthService.generateUrl(OAuthProvider.Provider.GOOGLE, "http://callback"))
                .thenReturn("http://oauth.google.com");

        var response = authService.socialUrl(OAuthProvider.Provider.GOOGLE, "http://callback");

        assertEquals("http://oauth.google.com", response);
    }

    @Test
    void socialAuthenticate_withValidProvider_shouldLoginIfUserExists() {
        var socialRequest = new AuthRequest.Social(OAuthProvider.Provider.GOOGLE, "token123");
        var userInfo = new OAuthProvider.UserInfo("id1", "user@test.com", "User Test", null,
                OAuthProvider.Provider.GOOGLE);
        var signUpRequest = new AuthRequest.SignUp("User Test", "user@test.com", "id1", null,
                OAuthProvider.Provider.GOOGLE);
        var auth = new UserResponse.Auth("user@test.com", "encodedPass");

        when(oauthService.getUserInfo(OAuthProvider.Provider.GOOGLE, "token123")).thenReturn(Optional.of(userInfo));
        when(mapper.toSignUpRequest(userInfo)).thenReturn(signUpRequest);
        when(userPolicy.getAuth("user@test.com")).thenReturn(Optional.of(auth));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(tokenHelper.generateToken(eq("user@test.com"), anyMap()))
                .thenReturn(new AuthResponse("token123", 1800L));

        var response = authService.socialAuthenticate(socialRequest);

        assertEquals("token123", response.accessToken());
    }

    @Test
    void socialAuthenticate_withInvalidToken_shouldThrowUnauthorized() {
        var socialRequest = new AuthRequest.Social(OAuthProvider.Provider.GOOGLE, "badToken");
        when(oauthService.getUserInfo(OAuthProvider.Provider.GOOGLE, "badToken")).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> authService.socialAuthenticate(socialRequest));
    }

    @Test
    void testProviderNullThrowsBadRequest() {
        AuthRequest.Social request = new AuthRequest.Social(null, "token");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.socialAuthenticate(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void testInvalidTokenThrowsUnauthorized() {
        AuthRequest.Social request = new AuthRequest.Social(OAuthProvider.Provider.GOOGLE, "invalid-token");
        when(oauthService.getUserInfo(request.provider(), request.token())).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.socialAuthenticate(request));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void testExistingUserTriggersLogin() {
        var socialRequest = new AuthRequest.Social(OAuthProvider.Provider.GOOGLE, "token123");
        var userInfo = new OAuthProvider.UserInfo("id1", "user@test.com", "User Test", null,
                OAuthProvider.Provider.GOOGLE);
        var signUpRequest = new AuthRequest.SignUp("User Test", "user@test.com", "id1", null,
                OAuthProvider.Provider.GOOGLE);
        var auth = new UserResponse.Auth("user@test.com", "encodedPass");

        when(oauthService.getUserInfo(socialRequest.provider(), socialRequest.token()))
                .thenReturn(Optional.of(userInfo));
        when(mapper.toSignUpRequest(userInfo)).thenReturn(signUpRequest);
        when(userPolicy.getAuth(signUpRequest.email())).thenReturn(Optional.of(auth));
        AuthResponse expectedResponse = new AuthResponse("token123", 1800L);
        AuthServiceImpl spyService = spy(authService);
        doReturn(expectedResponse).when(spyService).login(signUpRequest);

        AuthResponse response = spyService.socialAuthenticate(socialRequest);

        assertEquals(expectedResponse, response);
    }

    @Test
    void testNewUserTriggersRegister() {
        AuthRequest.Social request = new AuthRequest.Social(OAuthProvider.Provider.GOOGLE, "valid-token");
        var userInfo = new OAuthProvider.UserInfo("id1", "user@test.com", "User Test", null,
                OAuthProvider.Provider.GOOGLE);
        var signUpRequest = new AuthRequest.SignUp("User Test", "user@test.com", "id1", null,
                OAuthProvider.Provider.GOOGLE);

        when(oauthService.getUserInfo(request.provider(), request.token())).thenReturn(Optional.of(userInfo));
        when(mapper.toSignUpRequest(userInfo)).thenReturn(signUpRequest);
        when(userPolicy.getAuth(signUpRequest.email())).thenReturn(Optional.empty());
        AuthResponse expectedResponse = new AuthResponse("token123", 1800L);
        AuthServiceImpl spyService = spy(authService);
        doReturn(expectedResponse).when(spyService).register(signUpRequest);

        AuthResponse response = spyService.socialAuthenticate(request);

        assertEquals(expectedResponse, response);
    }

    @Test
    void refresh_withValidToken_shouldReturnNewToken() {
        var jwt = Jwt.withTokenValue("jwt")
                .header("alg", "HS256")
                .claim("scope", "USER")
                .subject("user@test.com")
                .build();
        var authentication = new JwtAuthenticationToken(jwt);

        var auth = new UserResponse.Auth("user@test.com", "encodedPass");
        when(userPolicy.getAuth("user@test.com")).thenReturn(Optional.of(auth));
        when(tokenHelper.generateToken(eq("user@test.com"), anyMap()))
                .thenReturn(new AuthResponse("newToken", 1800L));

        var response = authService.refresh(authentication);

        assertEquals("newToken", response.accessToken());
    }

    @Test
    void refresh_withoutScope_shouldThrowUnauthorized() {
        var jwt = Jwt.withTokenValue("jwt")
                .header("alg", "HS256")
                .subject("user@test.com")
                .build();
        var authentication = new JwtAuthenticationToken(jwt);

        assertThrows(ResponseStatusException.class, () -> authService.refresh(authentication));
    }
}
