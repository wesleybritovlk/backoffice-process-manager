package com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface OAuthProvider {
    OAuthProvider.Provider getProvider();

    boolean validateAccessToken(String accessToken, String userEmail);

    enum Provider {
        GOOGLE, MICROSOFT
    }
}

@Slf4j
@Component
@RequiredArgsConstructor
class GoogleOAuthProvider implements OAuthProvider {
    private final RestTemplate restTemplate;

    @Value("${oauth.google.user-info-uri}")
    private String userInfoUri;

    @Override
    public OAuthProvider.Provider getProvider() {
        return OAuthProvider.Provider.GOOGLE;
    }

    @Override
    public boolean validateAccessToken(String accessToken, String userEmail) {
        try {
            val response = restTemplate.getForEntity(userInfoUri + "?access_token={accessToken}", Map.class,
                    accessToken);
            if (response.getStatusCode().is2xxSuccessful()) {
                val body = response.getBody();
                if (body != null && userEmail.equals(body.get("email"))) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("Failed to validate access token for Google, error: {}", e.getMessage());
            return false;
        }
    }
}

@Slf4j
@Component
@RequiredArgsConstructor
class MicrosoftOAuthProvider implements OAuthProvider {
    private final RestTemplate restTemplate;

    @Value("${oauth.microsoft.user-info-uri}")
    private String userInfoUri;

    @Override
    public OAuthProvider.Provider getProvider() {
        return OAuthProvider.Provider.MICROSOFT;
    }

    @Override
    public boolean validateAccessToken(String accessToken, String userEmail) {
        try {
            val headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            val response = restTemplate.exchange(userInfoUri, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                val body = response.getBody();
                if (body != null && userEmail.equals(body.get("mail"))) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.error("Failed to validate access token for Microsoft, error: {}", e.getMessage());
            return false;
        }
    }
}
