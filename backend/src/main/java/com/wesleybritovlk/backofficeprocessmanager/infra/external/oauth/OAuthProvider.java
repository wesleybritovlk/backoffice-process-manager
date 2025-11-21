package com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.wesleybritovlk.backofficeprocessmanager.core.CommonResource;

import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface OAuthProvider {
    OAuthProvider.Provider getProvider();

    String generateAuthorizationUrl(String callbackUrl);

    Optional<UserInfo> getUserInfo(String token);

    enum Provider {
        GOOGLE, MICROSOFT
    }

    public record UserInfo(
            String id,
            String email,
            String name,
            String avatarUrl,
            OAuthProvider.Provider provider) {
    }
}

@Slf4j
@Component
@RequiredArgsConstructor
class GoogleOAuthProvider implements OAuthProvider {
    private final RestTemplate restTemplate;

    @Value("${oauth.google.client-id}")
    private String clientId;
    @Value("${oauth.google.authorization-uri}")
    private String authorizationUri;
    @Value("${oauth.google.scopes}")
    private String scopes;
    @Value("${oauth.google.user-info-uri}")
    private String userInfoUri;

    @Override
    public OAuthProvider.Provider getProvider() {
        return OAuthProvider.Provider.GOOGLE;
    }

    @Override
    public String generateAuthorizationUrl(String callbackUrl) {
        val encodedRedirect = URLEncoder.encode(callbackUrl, StandardCharsets.UTF_8);
        val encodedScopes = URLEncoder.encode(scopes, StandardCharsets.UTF_8);
        val urlBuilder = new StringBuilder(authorizationUri);
        urlBuilder.append("?client_id=").append(clientId);
        urlBuilder.append("&redirect_uri=").append(encodedRedirect);
        urlBuilder.append("&response_type=token");
        urlBuilder.append("&scope=").append(encodedScopes);
        return urlBuilder.toString();
    }

    @Override
    public Optional<UserInfo> getUserInfo(String accessToken) {
        try {
            val response = restTemplate.getForEntity(
                    userInfoUri + "?access_token={token}",
                    Map.class,
                    accessToken);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                val body = response.getBody();
                log.info("{}", CommonResource.toJsonStr(body));
                return Optional.of(new UserInfo(
                        body.get("sub").toString(),
                        body.get("email").toString(),
                        body.get("name").toString(),
                        body.get("picture").toString(),
                        Provider.GOOGLE));
            }
        } catch (Exception e) {
            log.error("Failed to fetch user info from Google: {}", e.getMessage());
        }
        return Optional.empty();
    }

}

@Slf4j
@Component
@RequiredArgsConstructor
class MicrosoftOAuthProvider implements OAuthProvider {
    private final RestTemplate restTemplate;

    @Value("${oauth.microsoft.client-id}")
    private String clientId;
    @Value("${oauth.microsoft.authorization-uri}")
    private String authorizationUri;
    @Value("${oauth.microsoft.scopes}")
    private String scopes;
    @Value("${oauth.microsoft.user-info-uri}")
    private String userInfoUri;

    @Override
    public OAuthProvider.Provider getProvider() {
        return OAuthProvider.Provider.MICROSOFT;
    }

    @Override
    public String generateAuthorizationUrl(String callbackUrl) {
        val encodedRedirect = URLEncoder.encode(callbackUrl, StandardCharsets.UTF_8);
        val encodedScopes = URLEncoder.encode(scopes, StandardCharsets.UTF_8);
        val urlBuilder = new StringBuilder(authorizationUri);
        urlBuilder.append("?client_id=").append(clientId);
        urlBuilder.append("&redirect_uri=").append(encodedRedirect);
        urlBuilder.append("&response_type=token");
        urlBuilder.append("&scope=").append(encodedScopes);
        return urlBuilder.toString();
    }

    private String getAvatarUrl(final HttpEntity<Object> entity) {
        String avatarUrl = null;
        try {
            val photoResponse = restTemplate.exchange(
                    "https://graph.microsoft.com/v1.0/me/photo/$value",
                    HttpMethod.GET,
                    entity,
                    byte[].class);
            if (photoResponse.getStatusCode().is2xxSuccessful() && photoResponse.getBody() != null) {
                val base64 = Base64.getEncoder().encodeToString(photoResponse.getBody());
                avatarUrl = "data:image/jpeg;base64," + base64;
            }
        } catch (Exception e) {
            log.warn("No profile photo found for Microsoft user: {}", e.getMessage());
        }
        return avatarUrl;
    }

    @Override
    public Optional<UserInfo> getUserInfo(String token) {
        try {
            val headers = new HttpHeaders();
            headers.setBearerAuth(token);
            val entity = new HttpEntity<>(headers);
            val response = restTemplate.exchange(
                    userInfoUri, HttpMethod.GET, entity, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                val body = response.getBody();
                log.info("{}", CommonResource.toJsonStr(body));
                val email = body.get("mail") != null ? body.get("mail").toString()
                        : body.get("userPrincipalName").toString();
                String avatarUrl = getAvatarUrl(entity);
                return Optional.of(new UserInfo(
                        body.get("id").toString(),
                        email,
                        body.get("displayName").toString(),
                        avatarUrl,
                        Provider.MICROSOFT));
            }
        } catch (Exception e) {
            log.error("Failed to fetch user info from Microsoft: {}", e.getMessage());
        }
        return Optional.empty();
    }

}
