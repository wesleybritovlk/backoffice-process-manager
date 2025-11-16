package com.wesleybritovlk.backofficeprocessmanager.app.user;

public interface UserResponse {
    public record Auth(
        String email,
        String passwordHash
    ) {
    }
}
