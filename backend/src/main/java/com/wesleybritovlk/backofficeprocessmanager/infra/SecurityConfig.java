package com.wesleybritovlk.backofficeprocessmanager.infra;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

import lombok.RequiredArgsConstructor;
import lombok.val;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    @Value("${rsa.public-key}")
    private RSAPublicKey publicKey;
    @Value("${rsa.private-key}")
    private RSAPrivateKey privateKey;

    private final AuthEntryPointFilter authEntryPointFilter;
    private final AccessDeniedFilter accessDeniedFilter;
    private final PublicWhitelistBearerTokenResolver bearerTokenResolver;

    protected static final String[] WHITE_LIST = {
            "/",
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/social",
            "/swagger-ui/**",
            "/v3/api-docs/**"
    };

    private static final List<String> ORIGIN_LIST = List.of(
            "http://127.0.0.1:*",
            "http://localhost:*");

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration global = new CorsConfiguration();
        global.setAllowCredentials(true);
        global.setAllowedOriginPatterns(ORIGIN_LIST);
        global.setAllowedHeaders(List.of("Origin", "Content-Type", "Accept", "Authorization"));
        global.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        global.setMaxAge(3600L);
        source.registerCorsConfiguration("/**", global);
        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(requests -> {
                    requests.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                    requests.requestMatchers(WHITE_LIST).permitAll();
                    authenticatedRoutes(requests);
                    requests.anyRequest().permitAll();
                })
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(bearerTokenResolver)
                        .jwt(jwt -> jwt.decoder(jwtDecoder())
                                .jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .accessDeniedHandler(accessDeniedFilter)
                        .authenticationEntryPoint(authEntryPointFilter))
                .headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin))
                .build();
    }

    private void authenticatedRoutes(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests) {
        requests.requestMatchers(HttpMethod.GET, "/api/v1/auth/refresh").hasAnyAuthority("USER");
        requests.requestMatchers("/api/v1/processes/**").hasAnyAuthority("USER");
        requests.requestMatchers("/api/v1/comments/**").hasAnyAuthority("USER");
        requests.requestMatchers("/api/v1/users/**").hasAnyAuthority("USER");
        requests.requestMatchers("/api/v1/dashboard/**").hasAnyAuthority("USER");
    }

    @Bean
    JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }

    @Bean
    JwtEncoder jwtEncoder() {
        val jwk = new RSAKey.Builder(this.publicKey).privateKey(privateKey).build();
        val jwkSource = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        val converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> Stream.ofNullable(jwt.getClaim("scope"))
                .map(Object::toString).map(SimpleGrantedAuthority::new)
                .map(GrantedAuthority.class::cast)
                .collect(Collectors.toList()));
        return converter;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}