package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    CommentEntity toEntity(CommentRequest.Create request, UUID createdBy, UUID processId);

    @Mapping(target = "id", source = "entity.id")
    @Mapping(target = "message", source = "request.message")
    CommentEntity toEntity(CommentEntity entity, CommentRequest.Update request);

    CommentResponse.Comment toResponse(CommentEntity entity, String createdByName, String repliedToName, boolean itsMe);

}
