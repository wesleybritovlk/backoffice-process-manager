package com.wesleybritovlk.backofficeprocessmanager.app.process;

import java.util.Optional;
import java.util.UUID;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProcessMapper {
    ProcessEntity toEntity(ProcessRequest.Create request, ProcessEnum.Status status, UUID createdBy);

    default ProcessEntity toEntity(ProcessEntity entity, ProcessRequest.Update request, UUID updatedBy) {
        return ProcessMapperHelper.toEntity(entity, request, updatedBy);
    }

    ProcessResponse.Process toResponse(ProcessEntity entity, String createdByName, String updatedByName);
}

interface ProcessMapperHelper {
    static ProcessEntity toEntity(ProcessEntity entity, ProcessRequest.Update request, UUID updatedBy) {
        return ProcessEntity.builder()
                .id(entity.getId())
                .createdBy(entity.getCreatedBy())
                .updatedBy(updatedBy)
                .title(entity.getTitle())
                .description(entity.getDescription())
                .status(request.status())
                .urgency(Optional.ofNullable(request.urgency()).orElse(entity.getUrgency()))
                .expiresAt(Optional.ofNullable(request.expiresAt()).orElse(entity.getExpiresAt()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .deletedAt(entity.getDeletedAt())
                .build();
    }
}