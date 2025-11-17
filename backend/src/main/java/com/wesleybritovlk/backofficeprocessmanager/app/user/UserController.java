package com.wesleybritovlk.backofficeprocessmanager.app.user;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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

@Tag(name = "Users", description = "Operations for managing Users")
public interface UserController {

        @Operation(summary = "Get a User")
        @ApiResponse(responseCode = "200", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = UserResponse.User.class))
        }))
        ResponseEntity<Map<String, Object>> getOne(JwtAuthenticationToken authentication);

        @Operation(summary = "Get a paginated list of Users")
        @ApiResponse(responseCode = "200", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "total_pages", schema = @Schema(type = "integer", example = "2")),
                        @SchemaProperty(name = "current_page", schema = @Schema(type = "integer", example = "0")),
                        @SchemaProperty(name = "total_elements", schema = @Schema(type = "integer", example = "25")),
                        @SchemaProperty(name = "page_size", schema = @Schema(type = "integer", example = "10")),
                        @SchemaProperty(name = "empty", schema = @Schema(type = "boolean", example = "false")),
                        @SchemaProperty(name = "is_last", schema = @Schema(type = "boolean", example = "false")),
                        @SchemaProperty(name = "is_first", schema = @Schema(type = "boolean", example = "true")),
                        @SchemaProperty(name = "data", array = @ArraySchema(schema = @Schema(type = "object", implementation = UserResponse.User.class)))
        }))
        ResponseEntity<Map<String, Object>> getAll(JwtAuthenticationToken authentication,
                        UserRequest.Page request);

        @Operation(summary = "Update an existing User")
        @ApiResponse(responseCode = "200", description = "User updated successfully", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "User updated successfully")),
                        @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = UserResponse.User.class))
        }))
        ResponseEntity<Map<String, Object>> update(JwtAuthenticationToken authentication,
                        UserRequest.Update request);

        @Operation(summary = "Delete a User")
        @ApiResponse(responseCode = "200", description = "User deleted successfully", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "User deleted successfully"))
        }))
        ResponseEntity<Map<String, Object>> delete(JwtAuthenticationToken authentication);

}

@RestController
@RequestMapping("api/v1/users")
@RequiredArgsConstructor
class UserControllerImpl implements UserController {
        private final UserService service;

        @Override
        @GetMapping
        public ResponseEntity<Map<String, Object>> getOne(JwtAuthenticationToken authentication) {
                val response = service.getOne(authentication);
                val resource = CommonResource.toData(response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @GetMapping("all")
        public ResponseEntity<Map<String, Object>> getAll(JwtAuthenticationToken authentication,
                        UserRequest.Page request) {
                val response = service.getAll(authentication, request);
                val resource = CommonResource.toPage(response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @PutMapping
        public ResponseEntity<Map<String, Object>> update(JwtAuthenticationToken authentication,
                        @Valid @RequestBody UserRequest.Update request) {
                val response = service.update(authentication, request);
                val resource = CommonResource.toMessage("User updated successfully", response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @DeleteMapping
        public ResponseEntity<Map<String, Object>> delete(JwtAuthenticationToken authentication) {
                service.delete(authentication);
                val resource = CommonResource.toMessage("User deleted successfully");
                return ResponseEntity.ok(resource);
        }

}