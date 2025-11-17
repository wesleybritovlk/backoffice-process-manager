package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;

public interface CommentRepository extends JpaRepository<CommentEntity, UUID> {

    Optional<CommentEntity> findByIdAndDeletedAtIsNull(UUID id);

    Page<CommentEntity> findAllByDeletedAtIsNull(Pageable pageable);

    boolean existsByIdAndCreatedByAndDeletedAtIsNull(UUID id, UUID createdBy);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @NativeQuery("""
            UPDATE comments
            SET seen_at = NOW()
            WHERE id = :commentId
                AND created_by <> :userId
                AND deleted_at IS NULL
            """)
    int updateSeenAt(UUID commentId, UUID userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @NativeQuery("""
            UPDATE comments
            SET deleted_at = NOW(),
                updated_at = NOW()
            WHERE id = :commentId
                AND deleted_at IS NULL
            """)
    int softDelete(UUID commentId);

    @NativeQuery("""
            SELECT * FROM comments
            WHERE deleted_at IS NULL
                AND (:processId IS NULL OR process_id = :processId)
            """)
    Page<CommentEntity> findComments(Pageable pageable, UUID processId);

    @NativeQuery("""
            SELECT created_by FROM comments
            WHERE id = :commentId
            """)
    Optional<UUID> findCreatedByByCommentId(UUID commentId);
}
