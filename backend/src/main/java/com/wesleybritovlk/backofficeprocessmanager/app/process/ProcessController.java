package com.wesleybritovlk.backofficeprocessmanager.app.process;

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

import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessRequest.Create;
import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessRequest.Page;
import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessRequest.Update;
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

@Tag(name = "Processes", description = "Operations for managing processes")
public interface ProcessController {
        @Operation(summary = "Create a new Process")
        @ApiResponse(responseCode = "201", description = "Process created successfully", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Process created successfully")),
                        @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = ProcessResponse.Process.class))
        }))
        ResponseEntity<Map<String, Object>> create(JwtAuthenticationToken authentication,
                        ProcessRequest.Create request);

        @Operation(summary = "Get a Process by ID")
        @ApiResponse(responseCode = "200", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = ProcessResponse.Process.class))
        }))
        ResponseEntity<Map<String, Object>> getOne(JwtAuthenticationToken authentication, UUID processId);

        @Operation(summary = "Get a paginated list of Processes")
        @ApiResponse(responseCode = "200", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "total_pages", schema = @Schema(type = "integer", example = "2")),
                        @SchemaProperty(name = "current_page", schema = @Schema(type = "integer", example = "0")),
                        @SchemaProperty(name = "total_elements", schema = @Schema(type = "integer", example = "25")),
                        @SchemaProperty(name = "page_size", schema = @Schema(type = "integer", example = "10")),
                        @SchemaProperty(name = "empty", schema = @Schema(type = "boolean", example = "false")),
                        @SchemaProperty(name = "is_last", schema = @Schema(type = "boolean", example = "false")),
                        @SchemaProperty(name = "is_first", schema = @Schema(type = "boolean", example = "true")),
                        @SchemaProperty(name = "data", array = @ArraySchema(schema = @Schema(type = "object", implementation = ProcessResponse.Process.class)))
        }))
        ResponseEntity<Map<String, Object>> getAll(JwtAuthenticationToken authentication,
                        ProcessRequest.Page request);

        @Operation(summary = "Update an existing Process")
        @ApiResponse(responseCode = "200", description = "Process updated successfully", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Process updated successfully")),
                        @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = ProcessResponse.Process.class))
        }))
        ResponseEntity<Map<String, Object>> update(JwtAuthenticationToken authentication,
                        ProcessRequest.Update request);

        @Operation(summary = "Delete a Process by ID")
        @ApiResponse(responseCode = "200", description = "Process deleted successfully", content = @Content(schemaProperties = {
                        @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Process deleted successfully"))
        }))
        ResponseEntity<Map<String, Object>> delete(JwtAuthenticationToken authentication, UUID processId);
}

@RestController
@RequestMapping("api/v1/processes")
@RequiredArgsConstructor
class ProcessControllerImpl implements ProcessController {
        private final ProcessService service;

        @Override
        @PostMapping
        public ResponseEntity<Map<String, Object>> create(JwtAuthenticationToken authentication,
                        @Valid @RequestBody Create request) {
                val response = service.create(authentication, request);
                val resource = CommonResource.toMessage("Process created successfully", response);
                return ResponseEntity.status(HttpStatus.CREATED).body(resource);
        }

        @Override
        @GetMapping("{processId}")
        public ResponseEntity<Map<String, Object>> getOne(JwtAuthenticationToken authentication,
                        @PathVariable UUID processId) {
                val response = service.getOne(processId);
                val resource = CommonResource.toData(response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @GetMapping
        public ResponseEntity<Map<String, Object>> getAll(JwtAuthenticationToken authentication, Page request) {
                val response = service.getAll(request);
                val resource = CommonResource.toPage(response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @PutMapping
        public ResponseEntity<Map<String, Object>> update(JwtAuthenticationToken authentication,
                        @Valid @RequestBody Update request) {
                val response = service.update(authentication, request);
                val resource = CommonResource.toMessage("Process updated successfully", response);
                return ResponseEntity.ok(resource);
        }

        @Override
        @DeleteMapping("{processId}")
        public ResponseEntity<Map<String, Object>> delete(JwtAuthenticationToken authentication,
                        @PathVariable UUID processId) {
                service.delete(authentication, processId);
                val resource = CommonResource.toMessage("Process deleted successfully");
                return ResponseEntity.ok(resource);
        }
}
