package com.wesleybritovlk.backofficeprocessmanager.app.auth;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wesleybritovlk.backofficeprocessmanager.core.CommonResource;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.val;

@Tag(name = "Auth", description = "Authentication operations")
public interface AuthController {
    @Operation(summary = "Login a user")
    @ApiResponse(responseCode = "200", description = "Successful user login", content = @Content(schemaProperties = {
            @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Success user login")),
            @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = AuthResponse.class))
    }))
    ResponseEntity<Map<String, Object>> login(AuthRequest request);

    @Operation(summary = "Register a user")
    @ApiResponse(responseCode = "200", description = "Successful user registration", content = @Content(schemaProperties = {
            @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Success user registration")),
            @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = AuthResponse.class))
    }))
    ResponseEntity<Map<String, Object>> register(AuthRequest request);

    @Operation(summary = "Authenticate a user (OAuth social login)")
    @ApiResponse(responseCode = "200", description = "Successful user authentication", content = @Content(schemaProperties = {
            @SchemaProperty(name = "message", schema = @Schema(type = "string", example = "Success user authentication")),
            @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = AuthResponse.class))
    }))
    ResponseEntity<Map<String, Object>> authenticate(AuthRequest request);

    @Operation(summary = "Refresh authentication token")
    @ApiResponse(responseCode = "200", description = "Successful token refresh", content = @Content(schemaProperties = {
            @SchemaProperty(name = "data", schema = @Schema(type = "object", implementation = AuthResponse.class))
    }))
    ResponseEntity<Map<String, Object>> refresh(JwtAuthenticationToken authentication);
}

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/auth")
class AuthControllerImpl implements AuthController {
    private final AuthService service;

    @Override
    @PostMapping("login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody AuthRequest request) {
        val response = service.login(request);
        val resource = CommonResource.toMessage("Success user login", response);
        return ResponseEntity.ok(resource);
    }

    @Override
    @PostMapping("register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody AuthRequest request) {
        val response = service.register(request);
        val resource = CommonResource.toMessage("Success user registration", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(resource);
    }

    @Override
    @PostMapping("authenticate")
    public ResponseEntity<Map<String, Object>> authenticate(@Valid @RequestBody AuthRequest request) {
        val response = service.authenticate(request);
        val resource = CommonResource.toMessage("Success user authentication", response);
        return ResponseEntity.ok(resource);
    }

    @Override
    @GetMapping("refresh")
    public ResponseEntity<Map<String, Object>> refresh(JwtAuthenticationToken authentication) {
        val response = service.refresh(authentication);
        val resource = CommonResource.toData(response);
        return ResponseEntity.ok(resource);
    }

}