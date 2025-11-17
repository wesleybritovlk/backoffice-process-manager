package com.wesleybritovlk.backofficeprocessmanager.app.user;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByDeletedAtIsNullAndEmail(String email);

    boolean existsByDeletedAtIsNullAndEmail(String email);

    Optional<UserEntity> findByIdAndDeletedAtIsNull(UUID id);

}
