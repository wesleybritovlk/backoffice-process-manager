package com.wesleybritovlk.backofficeprocessmanager.app.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class UserPolicyTest {

    private UserRepository repository;
    private UserMapper mapper;
    private UserPolicyImpl policy;

    private static final ZoneId ZONE = ZoneId.systemDefault();

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        mapper = mock(UserMapper.class);
        policy = new UserPolicyImpl(repository, mapper);
    }

    @Test
    void createAuth_shouldSaveAndReturnResponse() {
        UserRequest.Auth request = new UserRequest.Auth("user@test.com", "hash", "User Test", null);
        UserEntity entity = new UserEntity(UUID.randomUUID(), "user@test.com", "User Test", "hash", null, null, null,
                null);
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
        UserEntity entity = new UserEntity(UUID.randomUUID(), "user@test.com", "User Test", "hash", null, null, null,
                null);

        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.existsByDeletedAtIsNullAndEmail("user@test.com")).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> policy.createAuth(request));
    }

    @Test
    void getAuth_shouldReturnResponseWhenFound() {
        UserEntity entity = new UserEntity(UUID.randomUUID(), "user@test.com", "User Test", "hash", null, null, null,
                null);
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

    @Test
    void testGetUserBySubjectReturnsUser() {
        String subject = "test@example.com";
        UserEntity entity = new UserEntity(
                UUID.randomUUID(), subject, "Test User", "hash",
                "http://image.url", Instant.now(), Instant.now(), null);
        UserResponse.User userResponse = new UserResponse.User(entity.getId(), entity.getEmail(),
                entity.getFullName(), entity.getImageUrl(), entity.getCreatedAt(), false);

        when(repository.findByDeletedAtIsNullAndEmail(subject)).thenReturn(Optional.of(entity));
        when(mapper.toUserResponse(entity, false)).thenReturn(userResponse);

        Optional<UserResponse.User> result = policy.getUserBySubject(subject);

        assertTrue(result.isPresent());
        assertEquals(userResponse, result.get());
    }

    @Test
    void testGetUserBySubjectReturnsEmpty() {
        String subject = "notfound@example.com";
        when(repository.findByDeletedAtIsNullAndEmail(subject)).thenReturn(Optional.empty());

        Optional<UserResponse.User> result = policy.getUserBySubject(subject);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetUserByIdReturnsUser() {
        UUID id = UUID.randomUUID();
        UserEntity entity = new UserEntity(
                id, "test@example.com", "Test User", "hash",
                "http://image.url", Instant.now(), Instant.now(), null);
        UserResponse.User userResponse = new UserResponse.User(entity.getId(), entity.getEmail(),
                entity.getFullName(), entity.getImageUrl(), entity.getCreatedAt(), false);

        when(repository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.of(entity));
        when(mapper.toUserResponse(entity, false)).thenReturn(userResponse);

        Optional<UserResponse.User> result = policy.getUserById(id);

        assertTrue(result.isPresent());
        assertEquals(userResponse, result.get());
    }

    @Test
    void testGetUserByIdReturnsEmpty() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndDeletedAtIsNull(id)).thenReturn(Optional.empty());

        Optional<UserResponse.User> result = policy.getUserById(id);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetCountUsers() {
        when(repository.countByDeletedAtIsNull()).thenReturn(5L);

        long count = policy.getCountUsers();

        assertEquals(5L, count);
    }

    @Test
    void testGetCountUsersByDateRange() {
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 1, 31);

        Instant startInstant = start.atStartOfDay(ZONE).toInstant();
        Instant endInstant = end.plusDays(1).atStartOfDay(ZONE).minusNanos(1).toInstant();

        when(repository.countByDeletedAtIsNullAndCreatedAtBetween(startInstant, endInstant)).thenReturn(10L);

        long count = policy.getCountUsersByDateRange(start, end);

        assertEquals(10L, count);
    }
}
