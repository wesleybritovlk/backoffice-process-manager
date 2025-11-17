package com.wesleybritovlk.backofficeprocessmanager.app.user;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByDeletedAtIsNullAndEmail(String email);

    boolean existsByDeletedAtIsNullAndEmail(String email);

    Optional<UserEntity> findByIdAndDeletedAtIsNull(UUID id);

    @NativeQuery("""
            SELECT * FROM users
            WHERE deleted_at IS NULL
                AND (:search IS NULL OR email ILIKE CONCAT('%', :search, '%') OR full_name ILIKE CONCAT('%', :search, '%'))
            """)
    Page<UserEntity> findUsers(Pageable pageable, String search);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @NativeQuery("""
            UPDATE users
            SET deleted_at = now(),
                updated_at = now()
            WHERE id = :id
                AND deleted_at IS NULL
            """)
    int softDelete(UUID id);

    long countByDeletedAtIsNull();

    long countByDeletedAtIsNullAndCreatedAtBetween(ZonedDateTime startDateZdt, ZonedDateTime endDateZdt);

}
