package com.wesleybritovlk.backofficeprocessmanager.app.process;

import java.time.ZonedDateTime;
import java.util.UUID;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import io.swagger.v3.oas.annotations.media.Schema;

public interface ProcessResponse {
    @Schema(name = "ProcessResponseProcess")
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Process(
            UUID id,
            UUID createdBy,
            String createdByName,
            UUID updatedBy,
            String updatedByName,
            String title,
            String description,
            ProcessEnum.Status status,
            ProcessEnum.Urgency urgency,
            ZonedDateTime expiresAt,
            ZonedDateTime createdAt,
            ZonedDateTime updatedAt) {
    }
}
