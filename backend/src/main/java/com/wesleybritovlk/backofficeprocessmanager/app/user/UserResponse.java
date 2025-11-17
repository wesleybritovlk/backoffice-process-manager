package com.wesleybritovlk.backofficeprocessmanager.app.user;

import java.util.UUID;

public interface UserResponse {
    public record Auth(
        String email,
        String passwordHash
    ) {
    }

    public record User(
        UUID id,
        String email,
        String fullName,
        String imageUrl
    ) {
    }
}
