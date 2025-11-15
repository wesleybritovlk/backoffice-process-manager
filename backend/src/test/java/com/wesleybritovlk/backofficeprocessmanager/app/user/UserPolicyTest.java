package com.wesleybritovlk.backofficeprocessmanager.app.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class UserPolicyTest {

    private UserRepository repository;
    private UserMapper mapper;
    private UserPolicyImpl policy;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        mapper = mock(UserMapper.class);
        policy = new UserPolicyImpl(repository, mapper);
    }

    @Test
    void createAuth_shouldSaveAndReturnResponse() {
        UserRequest.Auth request = new UserRequest.Auth("user@test.com", "hash", "User Test", null);
        UserEntity entity = new UserEntity(UUID.randomUUID(), "user@test.com", "User Test", "hash", null, null, null, null);
        UserResponse.Auth response = new UserResponse.Auth("user@test.com", "hash");

        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.existsByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(false);
        when(repository.saveAndFlush(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        UserResponse.Auth result = policy.createAuth(request);

        assertEquals("user@test.com", result.email());
        assertEquals("hash", result.passwordHash());
        verify(repository).saveAndFlush(entity);
    }

    @Test
    void createAuth_shouldThrowWhenUserExists() {
        UserRequest.Auth request = new UserRequest.Auth("user@test.com", "hash", "User Test", null);
        UserEntity entity = new UserEntity(UUID.randomUUID(), "user@test.com", "User Test", "hash", null, null, null, null);

        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.existsByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> policy.createAuth(request));
    }

    @Test
    void getAuth_shouldReturnResponseWhenFound() {
        UserEntity entity = new UserEntity(UUID.randomUUID(), "user@test.com", "User Test", "hash", null, null, null, null);
        UserResponse.Auth response = new UserResponse.Auth("user@test.com", "hash");

        when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        Optional<UserResponse.Auth> result = policy.getAuth("user@test.com");

        assertEquals("user@test.com", result.get().email());
        assertEquals("hash", result.get().passwordHash());
    }

    @Test
    void getAuth_shouldReturnEmptyWhenNotFound() {
        when(repository.findByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(Optional.empty());

        Optional<UserResponse.Auth> result = policy.getAuth("user@test.com");

        assertEquals(Optional.empty(), result);
    }
}
