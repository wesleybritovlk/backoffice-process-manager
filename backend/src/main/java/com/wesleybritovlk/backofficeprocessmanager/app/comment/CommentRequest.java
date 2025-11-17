package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import java.util.UUID;

import org.springframework.data.domain.Sort.Direction;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public interface CommentRequest {

        @Schema(name = "CommentRequestCreate")
        @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
        public record Create(
                        @NotBlank(message = "'message' cannot be blank") String message,
                        UUID repliedTo) {
        }

        @Schema(name = "CommentRequestUpdate")
        @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
        public record Update(
                        @NotNull(message = "'id' cannot be null") UUID id,
                        @NotBlank(message = "'message' cannot be blank") String message) {
        }

        @Schema(name = "CommentRequestPage")
        public record Page(
                        @Schema(example = "0") Integer page,
                        @Schema(example = "10") Integer size,
                        @Schema(example = "DESC") Direction direction,
                        UUID processId) {
                public Page {
                        page = (page != null && page >= 0) ? page : 0;
                        size = (size != null && size > 0) ? size : 10;
                        direction = (direction != null) ? direction : Direction.DESC;
                }
        }
}
