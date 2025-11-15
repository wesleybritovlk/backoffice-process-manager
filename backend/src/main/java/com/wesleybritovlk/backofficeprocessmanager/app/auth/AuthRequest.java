package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(name = "AuthRequest")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record AuthRequest(
        @Size(min = 2) String fullName,
        @NotNull @Email @Schema(example = "example@example.com") String email,
        @NotNull @Size(min = 8) @Schema(example = "@Abc1234") String password,
        @Schema(example = "https://provider.avatar.com/a/image") String imageUrl,
        OAuthProvider.Provider provider) {
}
