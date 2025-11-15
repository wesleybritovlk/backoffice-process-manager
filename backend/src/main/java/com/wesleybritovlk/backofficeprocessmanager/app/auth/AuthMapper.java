package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserRequest;

@Mapper(componentModel = "spring")
public interface AuthMapper {
    @Mapping(target = "passwordHash", source = "password")
    UserRequest.Auth toUserRequest(AuthRequest request, String password);
}
