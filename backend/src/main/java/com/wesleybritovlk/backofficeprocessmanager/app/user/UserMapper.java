package com.wesleybritovlk.backofficeprocessmanager.app.user;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserEntity toEntity(UserRequest.Auth request);

    UserResponse.Auth toResponse(UserEntity entity);

    UserResponse.User toUserResponse(UserEntity entity, boolean itsMe);

    @Mapping(target = "fullName", source = "request.fullName")
    UserEntity toEntity(UserEntity user, UserRequest.Update request);
}