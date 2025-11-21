package com.wesleybritovlk.backofficeprocessmanager.app.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class UserControllerTest {

    private UserService service;
    private UserControllerImpl controller;
    private JwtAuthenticationToken authentication;

    @BeforeEach
    void setUp() {
        service = mock(UserService.class);
        controller = new UserControllerImpl(service);
        authentication = mock(JwtAuthenticationToken.class);
    }

    @Test
    void testGetOne() {
        UserResponse.User user = new UserResponse.User(
                UUID.randomUUID(), "test@example.com", "Test User",
                "http://image.url", Instant.now(), true);

        when(service.getOne(authentication)).thenReturn(user);

        ResponseEntity<Map<String, Object>> response = controller.getOne(authentication);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("data"));
        assertEquals(user, response.getBody().get("data"));
    }

    @Test
    void testGetAll() {
        UserRequest.Page pageRequest = new UserRequest.Page(0, 10, org.springframework.data.domain.Sort.Direction.DESC,
                "search");
        var user = new UserResponse.User(
                UUID.randomUUID(), "test@example.com", "Test User",
                "http://image.url", Instant.now(), false);

        // simulando um Page<UserResponse.User>
        org.springframework.data.domain.Page<UserResponse.User> page = new org.springframework.data.domain.PageImpl<>(
                java.util.List.of(user));

        when(service.getAll(authentication, pageRequest)).thenReturn(page);

        ResponseEntity<Map<String, Object>> response = controller.getAll(authentication, pageRequest);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("data"));
        assertEquals(java.util.List.of(user), response.getBody().get("data"));
    }

    @Test
    void testUpdate() {
        UserRequest.Update request = new UserRequest.Update("Updated Name", "http://new.image.url");
        UserResponse.User updated = new UserResponse.User(
                UUID.randomUUID(), "test@example.com", request.fullName(),
                request.imageUrl(), Instant.now(), true);

        when(service.update(authentication, request)).thenReturn(updated);

        ResponseEntity<Map<String, Object>> response = controller.update(authentication, request);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("User updated successfully", response.getBody().get("message"));
        assertEquals(updated, response.getBody().get("data"));
    }

    @Test
    void testDelete() {
        doNothing().when(service).delete(authentication);

        ResponseEntity<Map<String, Object>> response = controller.delete(authentication);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("User deleted successfully", response.getBody().get("message"));
    }
}
