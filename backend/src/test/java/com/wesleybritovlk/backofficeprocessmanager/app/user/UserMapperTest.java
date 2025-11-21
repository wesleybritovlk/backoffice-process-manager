package com.wesleybritovlk.backofficeprocessmanager.app.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserMapperTest {
    private UserMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new UserMapperImpl();
    }

    @Test
    void testHelperToEntityUpdatesFields() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        UserEntity original = new UserEntity(
                id,
                "test@example.com",
                "Original Name",
                "hash123",
                "http://image.url",
                now,
                now,
                null);

        UserRequest.Update updateRequest = new UserRequest.Update("Updated Name", "http://new.image.url");

        UserEntity updated = mapper.toEntity(original, updateRequest);

        assertEquals(id, updated.getId());
        assertEquals("test@example.com", updated.getEmail());
        assertEquals("Updated Name", updated.getFullName());
        assertEquals("hash123", updated.getPasswordHash());
        assertEquals("http://new.image.url", updated.getImageUrl());
        assertEquals(now, updated.getCreatedAt());
        assertEquals(now, updated.getUpdatedAt());
        assertNull(updated.getDeletedAt());
    }

    @Test
    void testHelperToEntityKeepsOriginalWhenUpdateFieldsNull() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        UserEntity original = new UserEntity(
                id,
                "test@example.com",
                "Original Name",
                "hash123",
                "http://image.url",
                now,
                now,
                null);

        UserRequest.Update updateRequest = new UserRequest.Update(null, null);

        UserEntity updated = mapper.toEntity(original, updateRequest);

        assertEquals("Original Name", updated.getFullName());
        assertEquals("http://image.url", updated.getImageUrl());
    }
}
