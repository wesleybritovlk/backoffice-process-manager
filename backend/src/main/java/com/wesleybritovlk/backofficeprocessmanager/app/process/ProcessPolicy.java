package com.wesleybritovlk.backofficeprocessmanager.app.process;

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
}

@Slf4j
@Service
@RequiredArgsConstructor
class ProcessPolicyImpl implements ProcessPolicy {
    private final ProcessRepository repository;
    private final ProcessMapper mapper;
    private final UserPolicy userPolicy;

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
}
