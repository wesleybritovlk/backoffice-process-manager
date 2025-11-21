package com.wesleybritovlk.backofficeprocessmanager.app.user;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface UserPolicy {
    UserResponse.Auth createAuth(UserRequest.Auth request);

    Optional<UserResponse.Auth> getAuth(String email);

    Optional<UserResponse.User> getUserBySubject(String subject);

    Optional<UserResponse.User> getUserById(UUID id);

    long getCountUsers();

    long getCountUsersByDateRange(LocalDate startDate, LocalDate endDate);
}

@Slf4j
@Service
@RequiredArgsConstructor
class UserPolicyImpl implements UserPolicy {
    private final UserRepository repository;
    private final UserMapper mapper;

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    @Override
    public UserResponse.Auth createAuth(UserRequest.Auth request) {
        log.info("Creating user auth with request email: {}", request.email());
        var entity = mapper.toEntity(request);
        val exists = repository.existsByDeletedAtIsNullAndEmail(entity.getEmail());
        if (exists) {
            log.error("User already exists with email: {}", entity.getEmail());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        }
        entity = repository.saveAndFlush(entity);
        log.info("User created with ID: {} and email: {}", entity.getId(), entity.getEmail());
        return mapper.toResponse(entity);
    }

    @Override
    public Optional<UserResponse.Auth> getAuth(String email) {
        log.info("Retrieving User auth with email: {}", email);
        return repository.findByDeletedAtIsNullAndEmail(email).map(mapper::toResponse);
    }

    @Override
    public Optional<UserResponse.User> getUserBySubject(String subject) {
        log.info("Retrieving User with subject: {}", subject);
        return repository.findByDeletedAtIsNullAndEmail(subject).map(
                user -> mapper.toUserResponse(user, false));
    }

    @Override
    public Optional<UserResponse.User> getUserById(UUID id) {
        log.info("Retrieving User with ID: {}", id);
        return repository.findByIdAndDeletedAtIsNull(id).map(
                user -> mapper.toUserResponse(user, false));
    }

    @Override
    public long getCountUsers() {
        return repository.countByDeletedAtIsNull();
    }

    @Override
    public long getCountUsersByDateRange(LocalDate startDate, LocalDate endDate) {
        val startDateZdt = startDate.atStartOfDay(ZONE);
        val endDateZdt = endDate.plusDays(1).atStartOfDay(ZONE).minusNanos(1);
        return repository.countByDeletedAtIsNullAndCreatedAtBetween(
                startDateZdt.toInstant(), endDateZdt.toInstant());
    }
}