package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserResponse;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface CommentService {
        CommentResponse.Comment create(JwtAuthenticationToken authentication, UUID processId,
                        CommentRequest.Create request);

        CommentResponse.Comment getOne(JwtAuthenticationToken authentication, UUID commentId);

        Page<CommentResponse.Comment> getAll(JwtAuthenticationToken authentication, CommentRequest.Page request);

        CommentResponse.Comment update(JwtAuthenticationToken authentication, CommentRequest.Update request);

        void delete(JwtAuthenticationToken authentication, UUID commentId);
}

@Slf4j
@Service
@RequiredArgsConstructor
class CommentServiceImpl implements CommentService {
        private final CommentRepository repository;
        private final CommentMapper mapper;
        private final ProcessPolicy processPolicy;
        private final UserPolicy userPolicy;

        @Override
        @Transactional
        public CommentResponse.Comment create(JwtAuthenticationToken authentication, UUID processId,
                        CommentRequest.Create request) {
                val jwt = authentication.getToken();
                val subject = jwt.getSubject();
                val user = userPolicy.getUserBySubject(subject)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "User not found"));
                val process = processPolicy.getProcessById(processId)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Process with ID " + processId + " does not exist."));
                log.info("Creating comment with user id: {} for process with ID: {}", user.id(), process.id());
                var entity = mapper.toEntity(request, user.id(), process.id());
                entity = repository.saveAndFlush(entity);
                val repliedToName = getRepliedToName(entity.getRepliedTo());
                log.info("Comment created with ID: {}", entity.getId());
                return mapper.toResponse(entity, user.fullName(), repliedToName, true);
        }

        private String getRepliedToName(UUID repliedToCommentId) {
                if (repliedToCommentId == null)
                        return null;
                val createdBy = repository.findCreatedByByCommentId(repliedToCommentId);
                if (createdBy.isEmpty())
                        return null;
                return userPolicy.getUserById(createdBy.get()).map(UserResponse.User::fullName).orElse(null);
        }

        @Override
        @Transactional
        public CommentResponse.Comment getOne(JwtAuthenticationToken authentication, UUID commentId) {
                log.info("Retrieving comment with ID: {}", commentId);
                val jwt = authentication.getToken();
                val subject = jwt.getSubject();
                val user = userPolicy.getUserBySubject(subject)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "User not found"));
                val entity = repository.findByIdAndDeletedAtIsNull(commentId)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Comment with ID " + commentId + " does not exist."));
                val createdByName = userPolicy.getUserById(entity.getCreatedBy())
                                .map(u -> u.fullName())
                                .orElse("Unknown User");
                val repliedToName = getRepliedToName(entity.getRepliedTo());
                log.info("Comment retrieved with ID: {}", entity.getId());
                val updated = repository.updateSeenAt(entity.getId(), user.id());
                if (updated > 0)
                        log.info("Updated seenAt for comment ID: {} by user ID: {}", entity.getId(), user.id());
                val itsMe = Objects.equals(user.id(), entity.getCreatedBy());
                return mapper.toResponse(entity, createdByName, repliedToName, itsMe);
        }

        private Pageable getPage(CommentRequest.Page request) {
                return PageRequest.of(request.page(), request.size(),
                                Sort.by(new Sort.Order(request.direction(), "created_at")));
        }

        @Override
        public Page<CommentResponse.Comment> getAll(JwtAuthenticationToken authentication,
                        CommentRequest.Page request) {
                log.info("Retrieving comments with filters: {}", request);
                val jwt = authentication.getToken();
                val subject = jwt.getSubject();
                val user = userPolicy.getUserBySubject(subject)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "User not found"));
                val pageable = getPage(request);
                val entities = repository.findComments(pageable, request.processId());
                log.info("Comments retrieved with total elements: {}", entities.getTotalElements());
                return entities.map(e -> {
                        val createdByName = userPolicy.getUserById(e.getCreatedBy())
                                        .map(UserResponse.User::fullName).orElse("Unknown User");
                        val repliedToName = getRepliedToName(e.getRepliedTo());
                        val itsMe = Objects.equals(user.id(), e.getCreatedBy());
                        return mapper.toResponse(e, createdByName, repliedToName, itsMe);
                });
        }

        @Override
        @Transactional
        public CommentResponse.Comment update(JwtAuthenticationToken authentication, CommentRequest.Update request) {
                log.info("Updating comment with ID: {}", request.id());
                val jwt = authentication.getToken();
                val subject = jwt.getSubject();
                val user = userPolicy.getUserBySubject(subject)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "User not found"));
                var entity = repository.findByIdAndDeletedAtIsNull(request.id())
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Comment with ID " + request.id() + " does not exist."));
                if (!Objects.equals(user.id(), entity.getCreatedBy())) {
                        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                                        "User is not authorized to update this comment.");
                }
                entity = mapper.toEntity(entity, request);
                entity = repository.saveAndFlush(entity);
                val repliedToName = getRepliedToName(entity.getRepliedTo());
                log.info("Comment updated with ID: {}", entity.getId());
                val itsMe = Objects.equals(user.id(), entity.getCreatedBy());
                return mapper.toResponse(entity, user.fullName(), repliedToName, itsMe);
        }

        @Override
        @Transactional
        public void delete(JwtAuthenticationToken authentication, UUID commentId) {
                log.info("Deleting comment with ID: {}", commentId);
                val jwt = authentication.getToken();
                val subject = jwt.getSubject();
                val user = userPolicy.getUserBySubject(subject)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                                                "User not found"));
                val exists = repository.existsByIdAndCreatedByAndDeletedAtIsNull(commentId, user.id());
                if (!exists) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                                        "Comment with ID " + commentId
                                                        + " does not exist or user is not authorized to delete it.");
                }
                val deleted = repository.softDelete(commentId);
                if (deleted == 0) {
                        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                                        "Failed to delete comment with ID " + commentId + ".");
                }
                log.info("Comment deleted with ID: {}", commentId);
        }

}
