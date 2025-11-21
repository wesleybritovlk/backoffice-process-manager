package com.wesleybritovlk.backofficeprocessmanager.app.process;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse;

import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface ProcessPolicy {
    Optional<ProcessResponse.Process> getProcessById(UUID processId);

    long getCountProcesses();

    long getCountProcessesByDateRange(LocalDate startDate, LocalDate endDate);

    long getCountProcessesByStatus(ProcessEnum.Status status);
}

@Slf4j
@Service
@RequiredArgsConstructor
class ProcessPolicyImpl implements ProcessPolicy {
    private final ProcessRepository repository;
    private final ProcessMapper mapper;
    private final UserPolicy userPolicy;

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    @Override
    public Optional<ProcessResponse.Process> getProcessById(UUID processId) {
        log.info("Fetching process by ID: {}", processId);
        return repository.findById(processId).map(entity -> {
            val createdByName = userPolicy.getUserById(entity.getCreatedBy())
                    .map(UserResponse.User::fullName)
                    .orElse("Unknown User");
            val updatedByName = userPolicy.getUserById(entity.getUpdatedBy())
                    .map(UserResponse.User::fullName)
                    .orElse(null);
            log.info("Process fetched with ID: {}", entity.getId());
            return mapper.toResponse(entity, createdByName, updatedByName);
        });
    }

    @Override
    public long getCountProcesses() {
        return repository.countByDeletedAtIsNull();
    }

    @Override
    public long getCountProcessesByDateRange(LocalDate startDate, LocalDate endDate) {
        val startDateZdt = startDate.atStartOfDay(ZONE);
        val endDateZdt = endDate.plusDays(1).atStartOfDay(ZONE).minusNanos(1);
        return repository.countByDeletedAtIsNullAndCreatedAtBetween(
            startDateZdt.toInstant(), endDateZdt.toInstant());
    }

    @Override
    public long getCountProcessesByStatus(ProcessEnum.Status status) {
        return repository.countByDeletedAtIsNullAndStatus(status);
    }
}
