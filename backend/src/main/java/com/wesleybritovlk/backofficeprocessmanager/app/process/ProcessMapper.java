package com.wesleybritovlk.backofficeprocessmanager.app.process;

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
                .urgency(request.urgency() != null ? request.urgency() : entity.getUrgency())
                .expiresAt(request.expiresAt() != null ? request.expiresAt() : entity.getExpiresAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .deletedAt(entity.getDeletedAt())
                .build();
    }
}