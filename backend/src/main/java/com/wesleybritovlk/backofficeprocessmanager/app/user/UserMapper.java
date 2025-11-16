package com.wesleybritovlk.backofficeprocessmanager.app.user;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserEntity toEntity(UserRequest.Auth request);

    UserResponse.Auth toResponse(UserEntity entity);

    UserResponse.User toUserResponse(UserEntity entity);
}