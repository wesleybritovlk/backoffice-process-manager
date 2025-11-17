package com.wesleybritovlk.backofficeprocessmanager.app.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;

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
}
