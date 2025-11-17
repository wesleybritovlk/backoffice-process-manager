package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import java.time.ZonedDateTime;
import java.util.UUID;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import io.swagger.v3.oas.annotations.media.Schema;

public interface CommentResponse {
    @Schema(name = "CommentResponseComment")
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Comment(
            String id,
            UUID processId,
            UUID createdBy,
            String createdByName,
            String message,
            UUID repliedTo,
            String repliedToName,
            ZonedDateTime seenAt,
            ZonedDateTime createdAt,
            ZonedDateTime updatedAt,
            boolean itsMe) {
    }
}
