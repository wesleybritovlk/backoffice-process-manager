package com.wesleybritovlk.backofficeprocessmanager.infra;

import java.util.Arrays;

import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class PublicWhitelistBearerTokenResolver implements BearerTokenResolver {

    private final AntPathMatcher matcher = new AntPathMatcher();
    private final DefaultBearerTokenResolver delegate = new DefaultBearerTokenResolver();

    @Override
    public String resolve(HttpServletRequest request) {
        String path = request.getRequestURI();
        boolean isPublic = Arrays.stream(SecurityConfig.WHITE_LIST)
                .anyMatch(pattern -> matcher.match(pattern, path));
        if (isPublic)
            return null;
        return delegate.resolve(request);
    }
}
