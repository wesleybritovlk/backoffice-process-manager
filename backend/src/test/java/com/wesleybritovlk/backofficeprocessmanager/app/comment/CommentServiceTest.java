package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import org.springframework.data.domain.Sort.Direction;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessResponse;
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
        private UUID repliedToId;
        private UUID createdById;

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
                repliedToId = UUID.randomUUID();
                createdById = UUID.randomUUID();
        }

        @Test
        void testCreateSuccess() {
                CommentRequest.Create request = new CommentRequest.Create("Hello world", null);
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);
                ProcessResponse.Process process = new ProcessResponse.Process(processId, userId, "User Test", null,
                                null,
                                "Title", "Desc", null, null, Instant.now(), Instant.now());
                CommentEntity entity = new CommentEntity(
                                commentId,
                                processId,
                                userId,
                                "Hello world",
                                null,
                                null,
                                Instant.now(),
                                Instant.now(),
                                null);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(processPolicy.getProcessById(processId)).thenReturn(Optional.of(process));
                when(mapper.toEntity(request, user.id(), process.id())).thenReturn(entity);
                when(repository.saveAndFlush(entity)).thenReturn(entity);
                when(mapper.toResponse(entity, user.fullName(), null, true))
                                .thenReturn(new CommentResponse.Comment(entity.getId().toString(), processId, userId,
                                                user.fullName(),
                                                entity.getMessage(), null, null, entity.getSeenAt(),
                                                entity.getCreatedAt(), entity.getUpdatedAt(), true));

                CommentResponse.Comment response = service.create(auth, processId, request);

                assertEquals(entity.getId().toString(), response.id());
                assertEquals("Hello world", response.message());
                assertEquals(user.fullName(), response.createdByName());
                assertTrue(response.itsMe());
        }

        @Test
        void testCreateUserNotFound() {
                CommentRequest.Create request = new CommentRequest.Create("Hello world", null);
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.create(auth, processId, request));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                assertEquals("User not found", ex.getReason());
        }

        @Test
        void testCreateProcessNotFound() {
                CommentRequest.Create request = new CommentRequest.Create("Hello world", null);
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(processPolicy.getProcessById(processId)).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.create(auth, processId, request));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
                assertTrue(ex.getReason().contains("does not exist"));
        }

        @Test
        void getOneSuccess() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null,
                                Instant.now(),
                                true);
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                CommentEntity entity = new CommentEntity(commentId, processId, userId, "message", null, null,
                                Instant.now(), Instant.now(), null);
                when(repository.findByIdAndDeletedAtIsNull(commentId)).thenReturn(Optional.of(entity));
                when(userPolicy.getUserById(userId)).thenReturn(Optional.of(user));
                when(repository.updateSeenAt(commentId, userId)).thenReturn(1);
                CommentResponse.Comment response = new CommentResponse.Comment(commentId.toString(), processId, userId,
                                "user test", "message", null, null, null, Instant.now(), Instant.now(), true);
                when(mapper.toResponse(entity, "user test", null, true)).thenReturn(response);
                CommentResponse.Comment result = service.getOne(auth, commentId);
                assertEquals(commentId.toString(), result.id());
                assertEquals("user test", result.createdByName());
        }

        @Test
        void testGetOneUnauthorizedUser() {
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.getOne(auth, commentId));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        }

        @Test
        void testGetOneCommentNotFound() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.findByIdAndDeletedAtIsNull(commentId)).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.getOne(auth, commentId));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }

        @Test
        void testGetOneCreatedByUnknownUser() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);
                CommentEntity entity = new CommentEntity(commentId, UUID.randomUUID(), userId, "Message", null,
                                null, Instant.now(), Instant.now(), null);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.findByIdAndDeletedAtIsNull(commentId)).thenReturn(Optional.of(entity));
                when(userPolicy.getUserById(userId)).thenReturn(Optional.empty());
                when(repository.updateSeenAt(entity.getId(), user.id())).thenReturn(0);
                CommentResponse.Comment response = new CommentResponse.Comment(commentId.toString(), processId, userId,
                                "Unknown User", "message", null, null, null, Instant.now(), Instant.now(), true);
                when(mapper.toResponse(entity, "Unknown User", null, true))
                                .thenReturn(response);

                CommentResponse.Comment result = service.getOne(auth, commentId);

                assertEquals("Unknown User", result.createdByName());
        }

        @Test
        void getAllSuccess() {
                CommentRequest.Page request = new CommentRequest.Page(0, 10,
                                Direction.ASC,
                                processId);
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null,
                                Instant.now(),
                                true);
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                CommentEntity entity = new CommentEntity(commentId, processId, userId, "message", null, null,
                                Instant.now(), Instant.now(), null);
                Page<CommentEntity> page = new PageImpl<>(List.of(entity));
                when(repository.findComments(any(Pageable.class), eq(processId))).thenReturn(page);
                when(userPolicy.getUserById(userId)).thenReturn(Optional.of(user));
                CommentResponse.Comment response = new CommentResponse.Comment(commentId.toString(), processId, userId,
                                "user test", "message", null, null, null, Instant.now(), Instant.now(), true);
                when(mapper.toResponse(entity, "user test", null, true)).thenReturn(response);
                Page<CommentResponse.Comment> result = service.getAll(auth, request);
                assertEquals(1, result.getTotalElements());
                assertEquals("user test", result.getContent().get(0).createdByName());
        }

        @Test
        void testGetAllUnauthorizedUser() {
                CommentRequest.Page request = new CommentRequest.Page(0, 10,
                                Direction.ASC,
                                processId);
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.getAll(auth, request));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        }

        @Test
        void updateSuccess() {
                CommentRequest.Update request = new CommentRequest.Update(commentId, "new message");
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null,
                                Instant.now(),
                                true);
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                CommentEntity entity = new CommentEntity(commentId, processId, userId, "message", null, null,
                                Instant.now(), Instant.now(), null);
                when(repository.findByIdAndDeletedAtIsNull(commentId)).thenReturn(Optional.of(entity));
                CommentEntity updatedEntity = new CommentEntity(commentId, processId, userId, "new message", null, null,
                                Instant.now(), Instant.now(), null);
                when(mapper.toEntity(entity, request)).thenReturn(updatedEntity);
                when(repository.saveAndFlush(updatedEntity)).thenReturn(updatedEntity);
                CommentResponse.Comment response = new CommentResponse.Comment(commentId.toString(), processId, userId,
                                "user test", "new message", null, null, null, Instant.now(), Instant.now(), true);
                when(mapper.toResponse(updatedEntity, "user test", null, true)).thenReturn(response);
                CommentResponse.Comment result = service.update(auth, request);
                assertEquals("new message", result.message());
        }

        @Test
        void deleteSuccess() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null,
                                Instant.now(),
                                true);
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, userId)).thenReturn(true);
                when(repository.softDelete(commentId)).thenReturn(1);
                assertDoesNotThrow(() -> service.delete(auth, commentId));
        }

        @Test
        void deleteNotFound() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null,
                                Instant.now(),
                                true);
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, userId)).thenReturn(false);
                assertThrows(ResponseStatusException.class, () -> service.delete(auth, commentId));
        }

        @Test
        void deleteFailed() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "user test", null,
                                Instant.now(),
                                true);
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, userId)).thenReturn(true);
                when(repository.softDelete(commentId)).thenReturn(0);
                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.delete(auth, commentId));
                assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.getStatusCode());
        }

        @Test
        void testDeleteUnauthorizedUser() {
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.delete(auth, commentId));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        }

        @Test
        void testDeleteSuccess() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, user.id())).thenReturn(true);
                when(repository.softDelete(commentId)).thenReturn(1);

                assertDoesNotThrow(() -> service.delete(auth, commentId));
        }

        @Test
        void testDeleteNotFound() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, user.id())).thenReturn(false);

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.delete(auth, commentId));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }

        @Test
        void testDeleteFailsSoftDeleteZero() {
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, user.id())).thenReturn(true);
                when(repository.softDelete(commentId)).thenReturn(0);

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.delete(auth, commentId));

                assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.getStatusCode());
        }

        @Test
        void testReturnNullWhenRepliedToIsNull() throws Exception {
                var method = CommentServiceImpl.class.getDeclaredMethod("getRepliedToName", UUID.class);
                method.setAccessible(true);
                String result = (String) method.invoke(service, (Object) null);
                assertNull(result);
        }

        @Test
        void testReturnNullWhenCreatedByEmpty() throws Exception {
                when(repository.findCreatedByByCommentId(repliedToId)).thenReturn(Optional.empty());
                var method = CommentServiceImpl.class.getDeclaredMethod("getRepliedToName", UUID.class);
                method.setAccessible(true);
                String result = (String) method.invoke(service, repliedToId);
                assertNull(result);
        }

        @Test
        void testReturnNullWhenUserNotFound() throws Exception {
                when(repository.findCreatedByByCommentId(repliedToId)).thenReturn(Optional.of(createdById));
                when(userPolicy.getUserById(createdById)).thenReturn(Optional.empty());
                var method = CommentServiceImpl.class.getDeclaredMethod("getRepliedToName", UUID.class);
                method.setAccessible(true);
                String result = (String) method.invoke(service, repliedToId);
                assertNull(result);
        }

        @Test
        void testReturnFullNameWhenUserFound() throws Exception {
                when(repository.findCreatedByByCommentId(repliedToId)).thenReturn(Optional.of(createdById));
                UserResponse.User user = new UserResponse.User(createdById, "user@test.com", "User Test", null,
                                Instant.now(), false);
                when(userPolicy.getUserById(createdById)).thenReturn(Optional.of(user));
                var method = CommentServiceImpl.class.getDeclaredMethod("getRepliedToName", UUID.class);
                method.setAccessible(true);
                String result = (String) method.invoke(service, repliedToId);
                assertEquals("User Test", result);
        }

        @Test
        void testUpdateUnauthorizedUser() {
                CommentRequest.Update request = new CommentRequest.Update(commentId, "Updated message");
                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.update(auth, request));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        }

        @Test
        void testUpdateCommentNotFound() {
                CommentRequest.Update request = new CommentRequest.Update(commentId, "Updated message");
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.findByIdAndDeletedAtIsNull(commentId)).thenReturn(Optional.empty());

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.update(auth, request));

                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }

        @Test
        void testUpdateForbiddenDifferentUser() {
                CommentRequest.Update request = new CommentRequest.Update(commentId, "Updated message");
                UserResponse.User user = new UserResponse.User(userId, "user@test.com", "User Test", null,
                                Instant.now(), false);
                CommentEntity entity = new CommentEntity(commentId, UUID.randomUUID(), UUID.randomUUID(), "Old message",
                                null,
                                null, Instant.now(), Instant.now(), null);

                when(userPolicy.getUserBySubject("user@test.com")).thenReturn(Optional.of(user));
                when(repository.findByIdAndDeletedAtIsNull(commentId)).thenReturn(Optional.of(entity));

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.update(auth, request));

                assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        }
}
