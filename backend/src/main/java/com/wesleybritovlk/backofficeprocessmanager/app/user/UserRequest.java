package com.wesleybritovlk.backofficeprocessmanager.app.user;

public interface UserRequest {
    public record Auth(
        String email,
        String passwordHash,
        String fullName,
        String imageUrl
    ) {
    }
}
