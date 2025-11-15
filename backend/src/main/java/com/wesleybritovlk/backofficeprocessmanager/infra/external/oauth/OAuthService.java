package com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider.Provider;

public interface OAuthService {
    boolean validate(OAuthProvider.Provider provider, String token, String email);
}

@Service
class OAuthServiceImpl implements OAuthService {
    private final Map<OAuthProvider.Provider, OAuthProvider> providers;

    public OAuthServiceImpl(List<OAuthProvider> providerList) {
        this.providers = providerList.stream().collect(Collectors.toMap(OAuthProvider::getProvider, p -> p));
    }

    @Override
    public boolean validate(Provider provider, String token, String email) {
        OAuthProvider p = providers.get(provider);
        if (p == null)
            return false;
        return p.validateAccessToken(token, email);
    }

}
