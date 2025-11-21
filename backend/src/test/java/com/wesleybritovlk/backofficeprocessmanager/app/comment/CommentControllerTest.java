package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class CommentControllerTest {

    private CommentService service;
    private CommentControllerImpl controller;
    private JwtAuthenticationToken authentication;

    @BeforeEach
    void setUp() {
        service = mock(CommentService.class);
        controller = new CommentControllerImpl(service);
        authentication = mock(JwtAuthenticationToken.class);
    }

    @Test
    void testCreate() {
        UUID processId = UUID.randomUUID();
        CommentRequest.Create request = new CommentRequest.Create("message", null);
        CommentResponse.Comment comment = new CommentResponse.Comment(
                UUID.randomUUID().toString(), processId, UUID.randomUUID(),
                "user", "message", null, null, Instant.now(), Instant.now(), Instant.now(), true);

        when(service.create(authentication, processId, request)).thenReturn(comment);

        ResponseEntity<Map<String, Object>> response = controller.create(authentication, processId, request);

        assertEquals(201, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Comment created successfully", response.getBody().get("message"));
    }

    @Test
    void testGetOne() {
        UUID commentId = UUID.randomUUID();
        CommentResponse.Comment comment = new CommentResponse.Comment(
                commentId.toString(), UUID.randomUUID(), UUID.randomUUID(),
                "user", "message", null, null, Instant.now(), Instant.now(), Instant.now(), false);

        when(service.getOne(authentication, commentId)).thenReturn(comment);

        ResponseEntity<Map<String, Object>> response = controller.getOne(authentication, commentId);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("data"));
        assertEquals(comment, response.getBody().get("data"));
    }

    @Test
    void testGetAll() {
        CommentRequest.Page pageRequest = new CommentRequest.Page(0, 10,
                org.springframework.data.domain.Sort.Direction.DESC, UUID.randomUUID());
        List<CommentResponse.Comment> comments = List.of(
                new CommentResponse.Comment(UUID.randomUUID().toString(), UUID.randomUUID(), UUID.randomUUID(),
                        "user", "message", null, null, Instant.now(), Instant.now(), Instant.now(), false));

        Page<CommentResponse.Comment> page = new PageImpl<>(comments);

        when(service.getAll(authentication, pageRequest)).thenReturn(page);

        ResponseEntity<Map<String, Object>> response = controller.getAll(authentication, pageRequest);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("data"));
        assertEquals(comments, response.getBody().get("data"));
    }

    @Test
    void testUpdate() {
        CommentRequest.Update request = new CommentRequest.Update(UUID.randomUUID(), "updated message");
        CommentResponse.Comment updated = new CommentResponse.Comment(
                request.id().toString(), UUID.randomUUID(), UUID.randomUUID(),
                "user", request.message(), null, null, Instant.now(), Instant.now(), Instant.now(), true);

        when(service.update(authentication, request)).thenReturn(updated);

        ResponseEntity<Map<String, Object>> response = controller.update(authentication, request);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Comment updated successfully", response.getBody().get("message"));
    }

    @Test
    void testDelete() {
        UUID commentId = UUID.randomUUID();

        doNothing().when(service).delete(authentication, commentId);

        ResponseEntity<Map<String, Object>> response = controller.delete(authentication, commentId);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Comment deleted successfully", response.getBody().get("message"));
    }
}
