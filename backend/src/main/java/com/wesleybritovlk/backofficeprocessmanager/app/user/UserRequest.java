package com.wesleybritovlk.backofficeprocessmanager.app.user;

import org.springframework.data.domain.Sort.Direction;

import jakarta.validation.constraints.NotBlank;

public interface UserRequest {
        public record Auth(
                        String email,
                        String passwordHash,
                        String fullName,
                        String imageUrl) {
        }

        public record Page(
                        Integer page,
                        Integer size,
                        String search,
                        Direction direction) {
        }

        public record Update(@NotBlank(message = "'fullName' cannot be blank") String fullName) {
        }
}
