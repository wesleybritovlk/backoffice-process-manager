package com.wesleybritovlk.backofficeprocessmanager.app.user;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

class UserServiceTest {

        private UserRepository repository;
        private UserMapper mapper;
        private UserServiceImpl service;
        private JwtAuthenticationToken auth;
        private UUID userId;

        @BeforeEach
        void setup() {
                repository = mock(UserRepository.class);
                mapper = mock(UserMapper.class);
                service = new UserServiceImpl(repository, mapper);
                Jwt jwt = Jwt.withTokenValue("token")
                                .subject("user@test.com")
                                .header("alg", "none")
                                .claim("sub", "user@test.com")
                                .build();
                auth = new JwtAuthenticationToken(jwt);
                userId = UUID.randomUUID();
        }

        @Test
        void getOneSuccess() {
                UserEntity entity = new UserEntity(userId, "user@test.com", "user test", "hash", null, Instant.now(),
                                Instant.now(), null);
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.of(entity));
                UserResponse.User response = new UserResponse.User(userId, "user@test.com", "user test", null,
                                Instant.now(), true);
                when(mapper.toUserResponse(entity, true)).thenReturn(response);
                UserResponse.User result = service.getOne(auth);
                assertEquals(userId, result.id());
                assertTrue(result.itsMe());
        }

        @Test
        void getOneUnauthorized() {
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.empty());
                assertThrows(ResponseStatusException.class, () -> service.getOne(auth));
        }

        @Test
        void getAllSuccess() {
                UserEntity entity = new UserEntity(userId, "user@test.com", "user test", "hash", null, Instant.now(),
                                Instant.now(), null);
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.of(entity));
                Page<UserEntity> page = new PageImpl<>(List.of(entity));
                when(repository.findUsers(any(Pageable.class), any())).thenReturn(page);
                UserResponse.User response = new UserResponse.User(userId, "user@test.com", "user test", null,
                                Instant.now(), true);
                when(mapper.toUserResponse(entity, true)).thenReturn(response);
                UserRequest.Page request = new UserRequest.Page(0, 10,
                                org.springframework.data.domain.Sort.Direction.ASC,
                                "search");
                Page<UserResponse.User> result = service.getAll(auth, request);
                assertEquals(1, result.getTotalElements());
                assertEquals("user test", result.getContent().get(0).fullName());
        }

        @Test
        void getAllUnauthorized() {
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.empty());
                UserRequest.Page request = new UserRequest.Page(0, 10,
                                org.springframework.data.domain.Sort.Direction.ASC,
                                "search");
                assertThrows(ResponseStatusException.class, () -> service.getAll(auth, request));
        }

        @Test
        void updateSuccess() {
                UserEntity entity = new UserEntity(userId, "user@test.com", "user test", "hash", null, Instant.now(),
                                Instant.now(), null);
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.of(entity));
                UserRequest.Update request = new UserRequest.Update("new name", "new image");
                UserEntity updatedEntity = new UserEntity(userId, "user@test.com", "new name", "hash", "new image",
                                Instant.now(), Instant.now(), null);
                when(mapper.toEntity(entity, request)).thenReturn(updatedEntity);
                when(repository.saveAndFlush(updatedEntity)).thenReturn(updatedEntity);
                UserResponse.User response = new UserResponse.User(userId, "user@test.com", "new name", "new image",
                                Instant.now(), true);
                when(mapper.toUserResponse(updatedEntity, true)).thenReturn(response);
                UserResponse.User result = service.update(auth, request);
                assertEquals("new name", result.fullName());
                assertEquals("new image", result.imageUrl());
        }

        @Test
        void updateUnauthorized() {
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.empty());
                UserRequest.Update request = new UserRequest.Update("new name", "new image");
                assertThrows(ResponseStatusException.class, () -> service.update(auth, request));
        }

        @Test
        void deleteSuccess() {
                UserEntity entity = new UserEntity(userId, "user@test.com", "user test", "hash", null, Instant.now(),
                                Instant.now(), null);
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.of(entity));
                when(repository.softDelete(userId)).thenReturn(1);
                assertDoesNotThrow(() -> service.delete(auth));
        }

        @Test
        void deleteUnauthorized() {
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.empty());
                assertThrows(ResponseStatusException.class, () -> service.delete(auth));
        }

        @Test
        void deleteFailed() {
                UserEntity entity = new UserEntity(userId, "user@test.com", "user test", "hash", null, Instant.now(),
                                Instant.now(), null);
                when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.of(entity));
                when(repository.softDelete(userId)).thenReturn(0);
                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.delete(auth));
                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }
}
