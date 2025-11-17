package com.wesleybritovlk.backofficeprocessmanager.app.process;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface ProcessService {
    ProcessResponse.Process create(JwtAuthenticationToken authentication, ProcessRequest.Create request);

    ProcessResponse.Process getOne(UUID processId);

    Page<ProcessResponse.Process> getAll(ProcessRequest.Page request);

    ProcessResponse.Process update(JwtAuthenticationToken authentication, ProcessRequest.Update request);

    void delete(JwtAuthenticationToken authentication, UUID processId);
}

@Slf4j
@Service
@RequiredArgsConstructor
class ProcessServiceImpl implements ProcessService {
    private final UserPolicy userPolicy;
    private final ProcessRepository repository;
    private final ProcessMapper mapper;

    @Override
    @Transactional
    public ProcessResponse.Process create(JwtAuthenticationToken authentication, ProcessRequest.Create request) {
        val jwt = authentication.getToken();
        val subject = jwt.getSubject();
        val user = userPolicy.getUserBySubject(subject)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        log.info("Creating process with user id: {}", user.id());
        var entity = mapper.toEntity(request, ProcessEnum.Status.OPEN, user.id());
        entity = repository.saveAndFlush(entity);
        log.info("Process created with ID: {}", entity.getId());
        return mapper.toResponse(entity, user.fullName(), null);
    }

    @Override
    public ProcessResponse.Process getOne(UUID processId) {
        log.info("Retrieving process with ID: {}", processId);
        val entity = repository.findByIdAndDeletedAtIsNull(processId).orElseThrow();
        val createdByName = userPolicy.getUserById(entity.getCreatedBy())
                .map(UserResponse.User::fullName).orElse("Unknown User");
        val updatedByName = userPolicy.getUserById(entity.getUpdatedBy())
                .map(UserResponse.User::fullName).orElse(null);
        log.info("Process retrieved with ID: {}", entity.getId());
        return mapper.toResponse(entity, createdByName, updatedByName);
    }

    private Pageable getPage(ProcessRequest.Page request) {
        return PageRequest.of(request.page(), request.size(),
                Sort.by(new Sort.Order(request.direction(), "created_at")));
    }

    @Override
    public Page<ProcessResponse.Process> getAll(ProcessRequest.Page request) {
        log.info("Retrieving processes with filters: {}", request);
        val pageable = this.getPage(request);
        val entities = repository.findProcesses(pageable,
                Optional.ofNullable(request.status()).map(Enum::name).orElse(null),
                Optional.ofNullable(request.urgency()).map(Enum::name).orElse(null),
                request.search());
        log.info("Processes retrieved with total elements: {}", entities.getTotalElements());
        return entities.map(e -> {
            val createdByName = userPolicy.getUserById(e.getCreatedBy())
                    .map(UserResponse.User::fullName).orElse("Unknown User");
            val updatedByName = userPolicy.getUserById(e.getUpdatedBy())
                    .map(UserResponse.User::fullName).orElse(null);
            return mapper.toResponse(e, createdByName, updatedByName);
        });
    }

    @Override
    @Transactional
    public ProcessResponse.Process update(JwtAuthenticationToken authentication, ProcessRequest.Update request) {
        log.info("Updating process with ID: {}", request.id());
        val jwt = authentication.getToken();
        val subject = jwt.getSubject();
        val user = userPolicy.getUserBySubject(subject)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        var entity = repository.findByIdAndDeletedAtIsNull(request.id()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Process not found"));
        entity = mapper.toEntity(entity, request, user.id());
        entity = repository.saveAndFlush(entity);
        val createdByName = userPolicy.getUserById(entity.getCreatedBy())
                .map(UserResponse.User::fullName).orElse("Unknown User");
        log.info("Process updated with ID: {}", entity.getId());
        return mapper.toResponse(entity, createdByName, user.fullName());
    }

    @Override
    @Transactional
    public void delete(JwtAuthenticationToken authentication, UUID processId) {
        log.info("Deleting process with ID: {}", processId);
        val jwt = authentication.getToken();
        val subject = jwt.getSubject();
        val user = userPolicy.getUserBySubject(subject)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        val statusIn = List.of(ProcessEnum.Status.OPEN, ProcessEnum.Status.CANCELLED);
        val exists = repository.existsByIdAndDeletedAtIsNullAndStatusIn(processId, statusIn);
        if (!exists) {
            log.error("Process not found or cannot be deleted with ID: {}", processId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Process not found or cannot be deleted (only OPEN or CANCELLED)");
        }
        val deleted = repository.softDelete(processId, user.id());
        if (deleted == 0) {
            log.error("Failed to delete process with ID: {}", processId);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete process");
        }
        log.info("Process deleted with ID: {}", processId);
    }

}
