package com.wesleybritovlk.backofficeprocessmanager.app.user;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse.User;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface UserService {
    UserResponse.User getOne(JwtAuthenticationToken authentication);

    Page<UserResponse.User> getAll(JwtAuthenticationToken authentication, UserRequest.Page request);

    UserResponse.User update(JwtAuthenticationToken authentication, UserRequest.Update request);

    void delete(JwtAuthenticationToken authentication);
}

@Slf4j
@Service
@RequiredArgsConstructor
class UserServiceImpl implements UserService {
    private final UserRepository repository;
    private final UserMapper mapper;

    @Override
    public UserResponse.User getOne(JwtAuthenticationToken authentication) {
        val jwt = authentication.getToken();
        val subject = jwt.getSubject();
        val user = repository.findByDeletedAtIsNullAndEmail(subject)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        log.info("Getting user with ID: {}", user.getId());
        return mapper.toUserResponse(user, true);
    }

    private Pageable getPage(UserRequest.Page request) {
        return PageRequest.of(request.page(), request.size(),
                Sort.by(new Sort.Order(request.direction(), "created_at")));
    }

    @Override
    public Page<User> getAll(JwtAuthenticationToken authentication, UserRequest.Page request) {
        log.info("Getting all users with filters: {}", request);
        val jwt = authentication.getToken();
        val subject = jwt.getSubject();
        val user = repository.findByDeletedAtIsNullAndEmail(subject)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        val pageable = getPage(request);
        val entities = repository.findUsers(pageable, request.search());
        log.info("Users retrieved with total elements: {}", entities.getTotalElements());
        return entities.map(e -> {
            val itsMe = Objects.equals(user.getId(), e.getId());
            return mapper.toUserResponse(e, itsMe);
        });
    }

    @Override
    @Transactional
    public UserResponse.User update(JwtAuthenticationToken authentication, UserRequest.Update request) {
        val jwt = authentication.getToken();
        val subject = jwt.getSubject();
        val user = repository.findByDeletedAtIsNullAndEmail(subject)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        log.info("Updating user with ID: {}", user.getId());
        var entity = mapper.toEntity(user, request);
        entity = repository.saveAndFlush(entity);
        log.info("User updated with ID: {}", entity.getId());
        return mapper.toUserResponse(entity, true);
    }

    @Override
    @Transactional
    public void delete(JwtAuthenticationToken authentication) {
        val jwt = authentication.getToken();
        val subject = jwt.getSubject();
        val user = repository.findByDeletedAtIsNullAndEmail(subject)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        log.info("Deleting user with ID: {}", user.getId());
        val deleted = repository.softDelete(user.getId());
        if (deleted == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }
}