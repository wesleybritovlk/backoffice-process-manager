package com.wesleybritovlk.backofficeprocessmanager.app.user;

import org.springframework.data.domain.Sort.Direction;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public interface UserRequest {
        public record Auth(
                        String email,
                        String passwordHash,
                        String fullName,
                        String imageUrl) {
        }

        public record Page(
                        @Schema(example = "0") Integer page,
                        @Schema(example = "10") Integer size,
                        @Schema(example = "DESC") Direction direction,
                        String search) {
                public Page {
                        page = (page != null && page >= 0) ? page : 0;
                        size = (size != null && size > 0) ? size : 10;
                        direction = (direction != null) ? direction : Direction.DESC;
                }
        }

        @Schema(name = "CommentRequestPage")
        @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
        public record Update(@NotBlank(message = "'fullName' cannot be blank") String fullName,
                        String imageUrl) {
        }
}
