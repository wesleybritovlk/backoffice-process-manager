package com.wesleybritovlk.backofficeprocessmanager.app.process;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse;

class ProcessServiceTest {

        private UserPolicy userPolicy;
        private ProcessRepository repository;
        private ProcessMapper mapper;
        private ProcessServiceImpl service;
        private JwtAuthenticationToken auth;
        private UUID processId;

        @BeforeEach
        void setup() {
                userPolicy = mock(UserPolicy.class);
                repository = mock(ProcessRepository.class);
                mapper = mock(ProcessMapper.class);
                service = new ProcessServiceImpl(userPolicy, repository, mapper);
                Jwt jwt = Jwt.withTokenValue("token")
                                .subject("user-subject")
                                .header("alg", "none")
                                .claim("sub", "user-subject")
                                .build();
                auth = new JwtAuthenticationToken(jwt);
                processId = UUID.randomUUID();
        }

        @Test
        void createProcessSuccess() {
                ProcessRequest.Create request = new ProcessRequest.Create("title", "desc", ProcessEnum.Urgency.LOW);
                UserResponse.User user = new UserResponse.User(processId, "user@test.com", "user test", null,
                                Instant.now(), false);
                when(userPolicy.getUserBySubject("user-subject")).thenReturn(Optional.of(user));
                ProcessEntity entity = ProcessEntity.builder()
                                .id(processId)
                                .createdBy(user.id())
                                .title("title")
                                .description("desc")
                                .status(ProcessEnum.Status.OPEN)
                                .urgency(ProcessEnum.Urgency.LOW)
                                .createdAt(Instant.now())
                                .build();
                when(mapper.toEntity(request, ProcessEnum.Status.OPEN, user.id())).thenReturn(entity);
                when(repository.saveAndFlush(entity)).thenReturn(entity);
                ProcessResponse.Process response = new ProcessResponse.Process(processId, user.id(), "user test", null,
                                null,
                                "title", "desc", ProcessEnum.Status.OPEN, ProcessEnum.Urgency.LOW, Instant.now(), null);
                when(mapper.toResponse(entity, "user test", null)).thenReturn(response);
                ProcessResponse.Process result = service.create(auth, request);
                assertEquals(processId, result.id());
                assertEquals("user test", result.createdByName());
        }

        @Test
        void createProcessUnauthorized() {
                ProcessRequest.Create request = new ProcessRequest.Create("title", "desc", ProcessEnum.Urgency.LOW);
                when(userPolicy.getUserBySubject("user-subject")).thenReturn(Optional.empty());
                assertThrows(ResponseStatusException.class, () -> service.create(auth, request));
        }

        @Test
        void getOneSuccess() {
                ProcessEntity entity = ProcessEntity.builder()
                                .id(processId)
                                .createdBy(processId)
                                .title("title")
                                .description("desc")
                                .status(ProcessEnum.Status.OPEN)
                                .urgency(ProcessEnum.Urgency.LOW)
                                .createdAt(Instant.now())
                                .build();
                when(repository.findByIdAndDeletedAtIsNull(processId)).thenReturn(Optional.of(entity));
                when(userPolicy.getUserById(processId)).thenReturn(Optional
                                .of(new UserResponse.User(processId, "user@test.com", "user test", null, Instant.now(),
                                                false)));
                ProcessResponse.Process response = new ProcessResponse.Process(processId, processId, "user test", null,
                                null,
                                "title", "desc", ProcessEnum.Status.OPEN, ProcessEnum.Urgency.LOW, Instant.now(), null);
                when(mapper.toResponse(entity, "user test", null)).thenReturn(response);
                ProcessResponse.Process result = service.getOne(processId);
                assertEquals(processId, result.id());
                assertEquals("user test", result.createdByName());
        }

        @Test
        void getAllSuccess() {
                ProcessRequest.Page request = new ProcessRequest.Page(0, 10, ProcessEnum.Status.OPEN,
                                ProcessEnum.Urgency.LOW,
                                "search", org.springframework.data.domain.Sort.Direction.ASC);
                ProcessEntity entity = ProcessEntity.builder()
                                .id(processId)
                                .createdBy(processId)
                                .title("title")
                                .description("desc")
                                .status(ProcessEnum.Status.OPEN)
                                .urgency(ProcessEnum.Urgency.LOW)
                                .createdAt(Instant.now())
                                .build();
                Page<ProcessEntity> page = new PageImpl<>(List.of(entity));
                when(repository.findProcesses(any(Pageable.class), any(), any(), any())).thenReturn(page);
                when(userPolicy.getUserById(processId)).thenReturn(Optional
                                .of(new UserResponse.User(processId, "user@test.com", "user test", null, Instant.now(),
                                                false)));
                ProcessResponse.Process response = new ProcessResponse.Process(processId, processId, "user test", null,
                                null,
                                "title", "desc", ProcessEnum.Status.OPEN, ProcessEnum.Urgency.LOW, Instant.now(), null);
                when(mapper.toResponse(entity, "user test", null)).thenReturn(response);
                Page<ProcessResponse.Process> result = service.getAll(request);
                assertEquals(1, result.getTotalElements());
                assertEquals("user test", result.getContent().get(0).createdByName());
        }

        @Test
        void updateSuccess() {
                ProcessRequest.Update request = new ProcessRequest.Update(processId, ProcessEnum.Status.OPEN,
                                ProcessEnum.Urgency.LOW);
                UserResponse.User user = new UserResponse.User(processId, "user@test.com", "user test", null,
                                Instant.now(), false);
                when(userPolicy.getUserBySubject("user-subject")).thenReturn(Optional.of(user));
                ProcessEntity entity = ProcessEntity.builder()
                                .id(processId)
                                .createdBy(processId)
                                .title("title")
                                .description("desc")
                                .status(ProcessEnum.Status.OPEN)
                                .urgency(ProcessEnum.Urgency.LOW)
                                .createdAt(Instant.now())
                                .build();
                when(repository.findByIdAndDeletedAtIsNull(processId)).thenReturn(Optional.of(entity));
                when(mapper.toEntity(entity, request, user.id())).thenReturn(entity);
                when(repository.saveAndFlush(entity)).thenReturn(entity);
                when(userPolicy.getUserById(processId)).thenReturn(Optional.of(user));
                ProcessResponse.Process response = new ProcessResponse.Process(processId, processId, "user test",
                                user.id(),
                                "user test",
                                "title", "desc", ProcessEnum.Status.OPEN, ProcessEnum.Urgency.LOW, Instant.now(),
                                Instant.now());
                when(mapper.toResponse(entity, "user test", "user test")).thenReturn(response);
                ProcessResponse.Process result = service.update(auth, request);
                assertEquals(processId, result.id());
                assertEquals("user test", result.updatedByName());
        }

        @Test
        void updateNotFound() {
                ProcessRequest.Update request = new ProcessRequest.Update(processId, ProcessEnum.Status.OPEN,
                                ProcessEnum.Urgency.LOW);
                UserResponse.User user = new UserResponse.User(processId, "user@test.com", "user test", null,
                                Instant.now(), false);
                when(userPolicy.getUserBySubject("user-subject")).thenReturn(Optional.of(user));
                when(repository.findByIdAndDeletedAtIsNull(processId)).thenReturn(Optional.empty());
                assertThrows(ResponseStatusException.class, () -> service.update(auth, request));
        }

        @Test
        void deleteSuccess() {
                UserResponse.User user = new UserResponse.User(processId, "user@test.com", "user test", null,
                                Instant.now(), false);
                when(userPolicy.getUserBySubject("user-subject")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndDeletedAtIsNullAndStatusIn(processId,
                                List.of(ProcessEnum.Status.OPEN, ProcessEnum.Status.CANCELLED))).thenReturn(true);
                when(repository.softDelete(processId, user.id())).thenReturn(1);
                assertDoesNotThrow(() -> service.delete(auth, processId));
        }

        @Test
        void deleteNotFound() {
                UserResponse.User user = new UserResponse.User(processId, "user@test.com", "user test", null,
                                Instant.now(), false);
                when(userPolicy.getUserBySubject("user-subject")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndDeletedAtIsNullAndStatusIn(processId,
                                List.of(ProcessEnum.Status.OPEN, ProcessEnum.Status.CANCELLED))).thenReturn(false);
                assertThrows(ResponseStatusException.class, () -> service.delete(auth, processId));
        }

        @Test
        void deleteFailsWhenSoftDeleteReturnsZero() {
                UserResponse.User user = new UserResponse.User(
                                processId,
                                "user@test.com",
                                "user test",
                                null,
                                Instant.now(),
                                false);

                when(userPolicy.getUserBySubject("user-subject")).thenReturn(Optional.of(user));
                when(repository.existsByIdAndDeletedAtIsNullAndStatusIn(
                                processId,
                                List.of(ProcessEnum.Status.OPEN, ProcessEnum.Status.CANCELLED))).thenReturn(true);
                when(repository.softDelete(processId, user.id())).thenReturn(0);

                ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                                () -> service.delete(auth, processId));

                assertEquals("500 INTERNAL_SERVER_ERROR \"Failed to delete process\"", ex.getMessage());
        }

}
