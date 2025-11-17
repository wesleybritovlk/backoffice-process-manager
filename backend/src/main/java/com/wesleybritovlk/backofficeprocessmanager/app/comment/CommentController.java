package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wesleybritovlk.backofficeprocessmanager.core.CommonResource;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.val;

@Tag(name = "Comments", description = "Operations for managing comments")
public interface CommentController {
        @Operation(summary = "Create a new comment")
        @ApiResponse(responseCode = "201", description = "Comment created successfully", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Comment created successfully")),
                        @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = CommentResponse.Comment.class))
        }))
        ResponseEntity<Map<String, Object>> create(JwtAuthenticationToken authentication, UUID processId,
                        CommentRequest.Create request);

        @Operation(summary = "Get a comment by ID")
        @ApiResponse(responseCode = "200", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = CommentResponse.Comment.class))
        }))
        ResponseEntity<Map<String, Object>> getOne(JwtAuthenticationToken authentication, UUID commentId);

        @Operation(summary = "Get a paginated list of comments")
        @ApiResponse(responseCode = "200", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "total_pages", schema = @Schema(type = "integer", example = "2")),
                        @SchemaProperty(name = "current_page", schema = @Schema(type = "integer", example = "0")),
                        @SchemaProperty(name = "total_elements", schema = @Schema(type = "integer", example = "25")),
                        @SchemaProperty(name = "page_size", schema = @Schema(type = "integer", example = "10")),
                        @SchemaProperty(name = "empty", schema = @Schema(type = "boolean", example = "false")),
                        @SchemaProperty(name = "is_last", schema = @Schema(type = "boolean", example = "false")),
                        @SchemaProperty(name = "is_first", schema = @Schema(type = "boolean", example = "true")),
                        @SchemaProperty(name = "data", array = @ArraySchema(schema = @Schema(type = "object", implementation = CommentResponse.Comment.class)))
        }))
        ResponseEntity<Map<String, Object>> getAll(JwtAuthenticationToken authentication,
                        CommentRequest.Page request);

        @Operation(summary = "Update an existing comment")
        @ApiResponse(responseCode = "200", description = "Comment updated successfully", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Comment updated successfully")),
                        @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = CommentResponse.Comment.class))
        }))
        ResponseEntity<Map<String, Object>> update(JwtAuthenticationToken authentication,
                        CommentRequest.Update request);

        @Operation(summary = "Delete a comment by ID")
        @ApiResponse(responseCode = "200", description = "Comment deleted successfully", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Comment deleted successfully"))
        }))
        ResponseEntity<Map<String, Object>> delete(JwtAuthenticationToken authentication, UUID commentId);

}

@RestController
@RequestMapping("api/v1/comments")
@RequiredArgsConstructor
class CommentControllerImpl implements CommentController {
        private final CommentService service;

        @Override
        @PostMapping("{processId}")
        public ResponseEntity<Map<String, Object>> create(JwtAuthenticationToken authentication,
                        @PathVariable UUID processId,
                        @Valid @RequestBody CommentRequest.Create request) {
                val response = service.create(authentication, processId, request);
                val resource = CommonResource.toMessage("Comment created successfully", response);
                return ResponseEntity.status(HttpStatus.CREATED).body(resource);
        }

        @Override
        @GetMapping("{commentId}")
        public ResponseEntity<Map<String, Object>> getOne(JwtAuthenticationToken authentication,
                        @PathVariable UUID commentId) {
                val response = service.getOne(authentication, commentId);
                val resource = CommonResource.toData(response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @GetMapping
        public ResponseEntity<Map<String, Object>> getAll(JwtAuthenticationToken authentication,
                        CommentRequest.Page request) {
                val response = service.getAll(authentication, request);
                val resource = CommonResource.toPage(response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @PutMapping
        public ResponseEntity<Map<String, Object>> update(JwtAuthenticationToken authentication,
                        @Valid @RequestBody CommentRequest.Update request) {
                val response = service.update(authentication, request);
                val resource = CommonResource.toMessage("Comment updated successfully", response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @DeleteMapping("{commentId}")
        public ResponseEntity<Map<String, Object>> delete(JwtAuthenticationToken authentication,
                        @PathVariable UUID commentId) {
                service.delete(authentication, commentId);
                val resource = CommonResource.toMessage("Comment deleted successfully");
                return ResponseEntity.ok(resource);
        }

}
