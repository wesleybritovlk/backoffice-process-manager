package com.wesleybritovlk.backofficeprocessmanager.app.process;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;

public interface ProcessRepository extends JpaRepository<ProcessEntity, UUID> {

        @NativeQuery("""
                        SELECT * FROM processes
                        WHERE deleted_at IS NULL
                        AND (:status IS NULL OR status = :status)
                        AND (:urgency IS NULL OR urgency = :urgency)
                        AND (:search IS NULL OR title ILIKE CONCAT('%', :search, '%') OR description ILIKE CONCAT('%', :search, '%'))
                        """)
        Page<ProcessEntity> findProcesses(Pageable pageable, String status, String urgency, String search);

        Optional<ProcessEntity> findByIdAndDeletedAtIsNull(UUID id);

        boolean existsByIdAndDeletedAtIsNullAndStatusIn(UUID id, List<ProcessEnum.Status> status);

        @Modifying(clearAutomatically = true, flushAutomatically = true)
        @NativeQuery("""
                        UPDATE processes
                        SET deleted_at = NOW(), updated_by = :updatedBy, updated_at = NOW()
                        WHERE id = :processId
                        AND deleted_at IS NULL
                        """)
        int softDelete(UUID processId, UUID updatedBy);

        long countByDeletedAtIsNull();

        long countByDeletedAtIsNullAndCreatedAtBetween(ZonedDateTime startDateZdt, ZonedDateTime endDateZdt);

        long countByDeletedAtIsNullAndStatus(ProcessEnum.Status status);
}
