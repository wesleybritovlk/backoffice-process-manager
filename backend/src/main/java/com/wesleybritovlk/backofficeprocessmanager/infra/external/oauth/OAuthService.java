package com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider.Provider;
import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider.UserInfo;

public interface OAuthService {
    String generateUrl(OAuthProvider.Provider provider, String callbackUrl);

    Optional<UserInfo> getUserInfo(OAuthProvider.Provider provider, String token);
}

@Service
class OAuthServiceImpl implements OAuthService {
    private final Map<OAuthProvider.Provider, OAuthProvider> providers;

    public OAuthServiceImpl(List<OAuthProvider> providerList) {
        this.providers = providerList.stream().collect(Collectors.toMap(OAuthProvider::getProvider, p -> p));
    }

    @Override
    public String generateUrl(Provider provider, String callbackUrl) {
        if (provider == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider must be specified");
        }
        if (callbackUrl == null || callbackUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Callback URL must be provided");
        }
        OAuthProvider p = providers.get(provider);
        if (p == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported OAuth provider: " + provider.name());
        return p.generateAuthorizationUrl(callbackUrl);
    }

    @Override
    public Optional<UserInfo> getUserInfo(Provider provider, String token) {
        if (provider == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider must be specified");
        }
        OAuthProvider p = providers.get(provider);
        if (p == null)
            return Optional.empty();
        return p.getUserInfo(token);
    }

}
