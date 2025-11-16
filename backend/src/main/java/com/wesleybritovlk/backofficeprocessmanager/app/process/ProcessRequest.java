package com.wesleybritovlk.backofficeprocessmanager.app.process;

import java.time.ZonedDateTime;
import java.util.UUID;

import org.springframework.data.domain.Sort.Direction;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public interface ProcessRequest {
    @Schema(name = "ProcessRequestCreate")
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Create(
            @NotBlank(message = "'title' cannot be blank") @Size(min = 2, message = "'title' must have at least 2 characters") String title,
            @NotBlank(message = "'description' cannot be blank") @Size(min = 2, message = "'description' must have at least 2 characters") String description,
            ProcessEnum.Urgency urgency,
            ZonedDateTime expiresAt) {
    }

    @Schema(name = "ProcessRequestUpdate")
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Update(
            @NotNull(message = "'id' cannot be null") UUID id,
            @NotNull(message = "'status' cannot be null") ProcessEnum.Status status,
            ProcessEnum.Urgency urgency,
            ZonedDateTime expiresAt) {
    }

    @Schema(name = "ProcessRequestPage")
    public record Page(
            @Schema(example = "0") Integer page,
            @Schema(example = "10") Integer size,
            ProcessEnum.Status status,
            ProcessEnum.Urgency urgency,
            String search,
            @Schema(example = "DESC") Direction direction) {

        public Page {
            page = (page != null && page >= 0) ? page : 0;
            size = (size != null && size > 0) ? size : 10;
            direction = (direction != null) ? direction : Direction.DESC;
        }
    }
}
