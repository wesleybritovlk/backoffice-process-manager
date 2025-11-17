package com.wesleybritovlk.backofficeprocessmanager.app.user;

import java.util.Optional;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserEntity toEntity(UserRequest.Auth request);

    UserResponse.Auth toResponse(UserEntity entity);

    UserResponse.User toUserResponse(UserEntity entity, boolean itsMe);

    default UserEntity toEntity(UserEntity user, UserRequest.Update request) {
        return UserMapperHelper.toEntity(user, request);
    }
}

interface UserMapperHelper {
    static UserEntity toEntity(UserEntity user, UserRequest.Update request) {
        return new UserEntity(
                user.getId(),
                user.getEmail(),
                Optional.ofNullable(request.fullName()).orElse(user.getFullName()),
                user.getPasswordHash(),
                Optional.ofNullable(request.imageUrl()).orElse(user.getImageUrl()),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getDeletedAt());
    }
}