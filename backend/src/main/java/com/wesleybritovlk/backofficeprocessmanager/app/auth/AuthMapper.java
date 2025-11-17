package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserRequest;
import com.wesleybritovlk.backofficeprocessmanager.infra.external.oauth.OAuthProvider;

@Mapper(componentModel = "spring")
public interface AuthMapper {
    @Mapping(target = "fullName", source = "name")
    @Mapping(target = "password", source = "id")
    @Mapping(target = "imageUrl", source = "avatarUrl")
    AuthRequest.SignUp toSignUpRequest(OAuthProvider.UserInfo request);

    @Mapping(target = "passwordHash", source = "password")
    UserRequest.Auth toUserRequest(AuthRequest.SignUp request, String password);
}
