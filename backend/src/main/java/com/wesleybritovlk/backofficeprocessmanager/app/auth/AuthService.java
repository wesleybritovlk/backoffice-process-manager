package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse;
import com.wesleybritovlk.backofficeprocessmanager.core.CommonResource;
import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider;
import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthService;

import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface AuthService {
    AuthResponse login(AuthRequest.SignUp request);

    AuthResponse register(AuthRequest.SignUp request);

    String socialUrl(OAuthProvider.Provider provider, String callbackUrl);

    AuthResponse socialAuthenticate(AuthRequest.Social request);

    AuthResponse refresh(JwtAuthenticationToken authentication);
}

@Slf4j
@Service
@RequiredArgsConstructor
class AuthServiceImpl implements AuthService {
    private final PasswordEncoder passwordEncoder;
    private final AuthTokenHelper tokenHelper;
    private final OAuthService oauthService;
    private final UserPolicy userPolicy;
    private final AuthMapper mapper;

    private static final Map<String, Object> DEFAULT_CLAIM = CommonResource
            .hashMap(CommonResource.entry("scope", "USER"));

    @Override
    public AuthResponse login(AuthRequest.SignUp request) {
        try {
            val auth = userPolicy.getAuth(request.email())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                            "Login failed Email or Password invalid"));
            log.info("User auth retrieved for login with email: {}", auth.email());
            if (request.provider() == null) {
                val isPasswordMatch = passwordEncoder.matches(request.password(), auth.passwordHash());
                if (!isPasswordMatch) {
                    log.error("Invalid password for user with email: {}", request.email());
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                            "Login failed Email or Password invalid");
                }
            }
            val token = tokenHelper.generateToken(auth.email(), DEFAULT_CLAIM);
            log.info("Token generated for user with email: {}", auth.email());
            return token;
        } catch (Exception e) {
            log.error("Error during user login: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login failed Email or Password invalid");
        }
    }

    @Override
    public AuthResponse register(AuthRequest.SignUp request) {
        if (request.fullName() == null) {
            log.error("Fullname is required for registration");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fullname is required for registration");
        }
        val password = passwordEncoder.encode(request.password());
        val userReq = mapper.toUserRequest(request, password);
        val auth = userPolicy.createAuth(userReq);
        log.info("user registered with email: {}", auth.email());
        val token = tokenHelper.generateToken(auth.email(), DEFAULT_CLAIM);
        log.info("Token generated for user with email: {}", auth.email());
        return token;
    }

    @Override
    public String socialUrl(OAuthProvider.Provider provider, String callbackUrl) {
        return oauthService.generateUrl(provider, callbackUrl);
    }

    @Override
    public AuthResponse socialAuthenticate(AuthRequest.Social request) {
        log.info("Processing social login/register request for provider: {}",
                request.provider() != null ? request.provider().name() : "null");
        if (request.provider() == null) {
            log.error("Provider not specified or invalid for social authentication.");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider not specified");
        }
        val oauthUserInfo = oauthService.getUserInfo(request.provider(), request.token());
        if (oauthUserInfo.isEmpty()) {
            log.error("Failed access token validation for provider: {}", request.provider().name());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, HttpStatus.UNAUTHORIZED.getReasonPhrase());
        }
        val signUpRequest = mapper.toSignUpRequest(oauthUserInfo.get());
        if (userPolicy.getAuth(signUpRequest.email()).isPresent()) {
            log.info("User already exists with email: {}, proceeding with login", signUpRequest.email());
            return login(signUpRequest);
        }
        log.info("Registering new user with provider: {}", request.provider().name());
        return register(signUpRequest);
    }

    private String resolveSubjectByScope(String scope, String subject) {
        val scopeHandlers = CommonResource.hashMapFn(
                CommonResource.entryFn("USER", s -> userPolicy.getAuth(s)
                        .map(UserResponse.Auth::email).orElse(null)));
        val handler = scopeHandlers.get(scope);
        if (ObjectUtils.isEmpty(handler)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token scope");
        }
        return handler.apply(subject);
    }

    @Override
    public AuthResponse refresh(JwtAuthenticationToken authentication) {
        try {
            val jwt = authentication.getToken();
            val scope = jwt.getClaimAsString("scope");
            if (ObjectUtils.isEmpty(scope)) {
                log.error("Token scope is missing");
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token scope");
            }
            val subject = this.resolveSubjectByScope(scope, jwt.getSubject());
            val token = tokenHelper.generateToken(subject, jwt.getClaims());
            log.info("Token refreshed with subject: {}", subject);
            return token;
        } catch (Exception e) {
            log.error("Error during token refresh: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token refresh failed");
        }
    }

}
