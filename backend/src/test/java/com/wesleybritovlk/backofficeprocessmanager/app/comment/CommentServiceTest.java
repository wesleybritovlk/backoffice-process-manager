package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.ZonedDateTime;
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

import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse;

class CommentServiceTest {

    private CommentRepository repository;
    private CommentMapper mapper;
    private ProcessPolicy processPolicy;
    private UserPolicy userPolicy;
    private CommentServiceImpl service;
    private JwtAuthenticationToken auth;
    private UUID commentId;
    private UUID processId;
    private UUID userId;

    @BeforeEach
    void setup() {
        repository = mock(CommentRepository.class);
        mapper = mock(CommentMapper.class);
        processPolicy = mock(ProcessPolicy.class);
        userPolicy = mock(UserPolicy.class);
        service = new CommentServiceImpl(repository, mapper, processPolicy, userPolicy);
        Jwt jwt = Jwt.withTokenValue("token")
                .subject("user@test.com")
                .header("alg", "none")
                .claim("sub", "user@test.com")
                .build();
        auth = new JwtAuthenticationToken(jwt);
        commentId = UUID.randomUUID();
        processId = UUID.randomUUID();
        userId = UUID.randomUUID();
    }

    @Test
    void getOneSuccess() {
        UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null, ZonedDateTime.now(),
                true);
        when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
        CommentEntity entity = new CommentEntity(commentId, processId, userId, "message", null, null,
                ZonedDateTime.now(), ZonedDateTime.now(), null);
        when(repository.findByIdAndDeletedAtIsNull(commentId)).thenReturn(Optional.of(entity));
        when(userPolicy.getUserById(userId)).thenReturn(Optional.of(user));
        when(repository.updateSeenAt(commentId, userId)).thenReturn(1);
        CommentResponse.Comment response = new CommentResponse.Comment(commentId.toString(), processId, userId,
                "user test", "message", null, null, null, ZonedDateTime.now(), ZonedDateTime.now(), true);
        when(mapper.toResponse(entity, "user test", null, true)).thenReturn(response);
        CommentResponse.Comment result = service.getOne(auth, commentId);
        assertEquals(commentId.toString(), result.id());
        assertEquals("user test", result.createdByName());
    }

    @Test
    void getAllSuccess() {
        CommentRequest.Page request = new CommentRequest.Page(0, 10, org.springframework.data.domain.Sort.Direction.ASC,
                processId);
        UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null, ZonedDateTime.now(),
                true);
        when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
        CommentEntity entity = new CommentEntity(commentId, processId, userId, "message", null, null,
                ZonedDateTime.now(), ZonedDateTime.now(), null);
        Page<CommentEntity> page = new PageImpl<>(List.of(entity));
        when(repository.findComments(any(Pageable.class), eq(processId))).thenReturn(page);
        when(userPolicy.getUserById(userId)).thenReturn(Optional.of(user));
        CommentResponse.Comment response = new CommentResponse.Comment(commentId.toString(), processId, userId,
                "user test", "message", null, null, null, ZonedDateTime.now(), ZonedDateTime.now(), true);
        when(mapper.toResponse(entity, "user test", null, true)).thenReturn(response);
        Page<CommentResponse.Comment> result = service.getAll(auth, request);
        assertEquals(1, result.getTotalElements());
        assertEquals("user test", result.getContent().get(0).createdByName());
    }

    @Test
    void updateSuccess() {
        CommentRequest.Update request = new CommentRequest.Update(commentId, "new message");
        UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null, ZonedDateTime.now(),
                true);
        when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
        CommentEntity entity = new CommentEntity(commentId, processId, userId, "message", null, null,
                ZonedDateTime.now(), ZonedDateTime.now(), null);
        when(repository.findByIdAndDeletedAtIsNull(commentId)).thenReturn(Optional.of(entity));
        CommentEntity updatedEntity = new CommentEntity(commentId, processId, userId, "new message", null, null,
                ZonedDateTime.now(), ZonedDateTime.now(), null);
        when(mapper.toEntity(entity, request)).thenReturn(updatedEntity);
        when(repository.saveAndFlush(updatedEntity)).thenReturn(updatedEntity);
        CommentResponse.Comment response = new CommentResponse.Comment(commentId.toString(), processId, userId,
                "user test", "new message", null, null, null, ZonedDateTime.now(), ZonedDateTime.now(), true);
        when(mapper.toResponse(updatedEntity, "user test", null, true)).thenReturn(response);
        CommentResponse.Comment result = service.update(auth, request);
        assertEquals("new message", result.message());
    }

    @Test
    void deleteSuccess() {
        UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null, ZonedDateTime.now(),
                true);
        when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
        when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, userId)).thenReturn(true);
        when(repository.softDelete(commentId)).thenReturn(1);
        assertDoesNotThrow(() -> service.delete(auth, commentId));
    }

    @Test
    void deleteNotFound() {
        UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null, ZonedDateTime.now(),
                true);
        when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
        when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, userId)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.delete(auth, commentId));
    }

    @Test
    void deleteFailed() {
        UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null, ZonedDateTime.now(),
                true);
        when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
        when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, userId)).thenReturn(true);
        when(repository.softDelete(commentId)).thenReturn(0);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.delete(auth, commentId));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.getStatusCode());
    }
}
