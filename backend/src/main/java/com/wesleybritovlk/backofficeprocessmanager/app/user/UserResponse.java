package com.wesleybritovlk.backofficeprocessmanager.app.user;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import io.swagger.v3.oas.annotations.media.Schema;

public interface UserResponse {
        public record Auth(
                        String email,
                        String passwordHash) {
        }

        @Schema(name = "UserResponseUser")
        @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
        public record User(
                        UUID id,
                        String email,
                        String fullName,
                        String imageUrl,
                        Instant createdAt,
                        boolean itsMe) {
        }
}
