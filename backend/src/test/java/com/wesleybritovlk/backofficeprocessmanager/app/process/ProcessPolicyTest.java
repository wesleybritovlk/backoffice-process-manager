package com.wesleybritovlk.backofficeprocessmanager.app.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse;

class ProcessPolicyTest {

    private ProcessRepository repository;
    private ProcessMapper mapper;
    private UserPolicy userPolicy;
    private ProcessPolicyImpl policy;
    private UUID processId;

    @BeforeEach
    void setup() {
        repository = mock(ProcessRepository.class);
        mapper = mock(ProcessMapper.class);
        userPolicy = mock(UserPolicy.class);
        policy = new ProcessPolicyImpl(repository, mapper, userPolicy);
        processId = UUID.randomUUID();
    }

    @Test
    void getProcessByIdNotFound() {
        when(repository.findById(processId)).thenReturn(Optional.empty());
        Optional<ProcessResponse.Process> result = policy.getProcessById(processId);
        assertTrue(result.isEmpty());
    }

    @Test
    void getCountProcessesSuccess() {
        when(repository.countByDeletedAtIsNull()).thenReturn(5L);
        long count = policy.getCountProcesses();
        assertEquals(5L, count);
    }

    @Test
    void getCountProcessesByDateRangeSuccess() {
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 1, 31);
        when(repository.countByDeletedAtIsNullAndCreatedAtBetween(any(), any())).thenReturn(3L);
        long count = policy.getCountProcessesByDateRange(start, end);
        assertEquals(3L, count);
    }

    @Test
    void getCountProcessesByStatusSuccess() {
        when(repository.countByDeletedAtIsNullAndStatus(ProcessEnum.Status.OPEN)).thenReturn(7L);
        long count = policy.getCountProcessesByStatus(ProcessEnum.Status.OPEN);
        assertEquals(7L, count);
    }

    @Test
    void testGetProcessByIdReturnsProcessWithNames() {
        UUID createdBy = UUID.randomUUID();
        UUID updatedBy = UUID.randomUUID();
        ProcessEntity entity = ProcessEntity.builder()
                .id(processId)
                .createdBy(createdBy)
                .updatedBy(updatedBy)
                .title("Title")
                .description("Description")
                .status(ProcessEnum.Status.OPEN)
                .urgency(ProcessEnum.Urgency.HIGH)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        ProcessResponse.Process response = new ProcessResponse.Process(
                entity.getId(),
                entity.getCreatedBy(),
                "Creator Name",
                entity.getUpdatedBy(),
                "Updater Name",
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getUrgency(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());

        when(repository.findById(processId)).thenReturn(Optional.of(entity));
        when(userPolicy.getUserById(createdBy)).thenReturn(Optional.of(
                new UserResponse.User(createdBy, "creator@example.com", "Creator Name", null, Instant.now(), false)));
        when(userPolicy.getUserById(updatedBy)).thenReturn(Optional.of(
                new UserResponse.User(updatedBy, "updater@example.com", "Updater Name", null, Instant.now(), false)));
        when(mapper.toResponse(entity, "Creator Name", "Updater Name")).thenReturn(response);

        Optional<ProcessResponse.Process> result = policy.getProcessById(processId);

        assertTrue(result.isPresent());
        assertEquals(response, result.get());
        assertEquals("Creator Name", result.get().createdByName());
        assertEquals("Updater Name", result.get().updatedByName());
    }

    @Test
    void testGetProcessByIdReturnsUnknownUserWhenCreatorNotFound() {
        UUID createdBy = UUID.randomUUID();
        ProcessEntity entity = ProcessEntity.builder()
                .id(processId)
                .createdBy(createdBy)
                .updatedBy(null)
                .title("Title")
                .description("Description")
                .status(ProcessEnum.Status.OPEN)
                .urgency(ProcessEnum.Urgency.LOW)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        ProcessResponse.Process response = new ProcessResponse.Process(
                entity.getId(),
                entity.getCreatedBy(),
                "Unknown User",
                null,
                null,
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getUrgency(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());

        when(repository.findById(processId)).thenReturn(Optional.of(entity));
        when(userPolicy.getUserById(createdBy)).thenReturn(Optional.empty());
        when(mapper.toResponse(entity, "Unknown User", null)).thenReturn(response);

        Optional<ProcessResponse.Process> result = policy.getProcessById(processId);

        assertTrue(result.isPresent());
        assertEquals("Unknown User", result.get().createdByName());
        assertNull(result.get().updatedByName());
    }
}
