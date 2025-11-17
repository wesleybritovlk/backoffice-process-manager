package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface AuthRequest {
        public record Social(
                        @NotNull(message = "'provider' cannot be null") OAuthProvider.Provider provider,
                        @NotNull(message = "'token' cannot be null") String token) {
        }

        public record SignUp(
                        @Size(min = 2, message = "'fullName' must have at least 2 characters") String fullName,
                        @NotNull(message = "'email' cannot be null") @Email @Schema(example = "example@example.com") String email,
                        @NotNull(message = "'password' cannot be null") @Size(min = 8) @Schema(example = "@Abc1234") String password,
                        @Schema(example = "https://provider.avatar.com/a/image") String imageUrl,
                        OAuthProvider.Provider provider) {
        }
}
