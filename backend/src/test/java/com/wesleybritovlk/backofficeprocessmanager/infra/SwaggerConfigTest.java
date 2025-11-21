package com.wesleybritovlk.backofficeprocessmanager.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.method.HandlerMethod;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityScheme;

class SwaggerConfigTest {

    private SwaggerConfig swaggerConfig;

    @BeforeEach
    void setUp() {
        swaggerConfig = new SwaggerConfig();
        ReflectionTestUtils.setField(swaggerConfig, "appName", "Backoffice Process Manager");
        ReflectionTestUtils.setField(swaggerConfig, "appVersion", "2.0.0");
        ReflectionTestUtils.setField(swaggerConfig, "appDescription", "Backoffice API documentation");
        ReflectionTestUtils.setField(swaggerConfig, "appContactName", "Wesley Brito");
        ReflectionTestUtils.setField(swaggerConfig, "appContactEmail", "backoffice@example.com");
    }

    @Test
    void testOpenAPIBean() {
        OpenAPI openAPI = swaggerConfig.openAPI();
        Info info = openAPI.getInfo();
        assertEquals("Backoffice Process Manager Documentation", info.getTitle());
        assertEquals("2.0.0", info.getVersion());
        assertEquals("Backoffice API documentation", info.getDescription());
        Contact contact = info.getContact();
        assertEquals("Wesley Brito", contact.getName());
        assertEquals("backoffice@example.com", contact.getEmail());

        SecurityScheme scheme = openAPI.getComponents().getSecuritySchemes().get("Bearer Authentication");
        assertNotNull(scheme);
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
    }

    @Test
    void testGetUnauthorizedSchema() {
        String timestamp = "2025-11-21T03:25:00Z";
        ObjectSchema schema = (ObjectSchema) ReflectionTestUtils.invokeMethod(swaggerConfig, "getUnauthorizedSchema",
                timestamp);
        assertEquals(timestamp, ((StringSchema) schema.getProperties().get("timestamp")).getExample());
        assertEquals(401, ((IntegerSchema) schema.getProperties().get("status")).getExample());
        assertEquals("Unauthorized", ((StringSchema) schema.getProperties().get("error")).getExample());
        assertEquals("Full authentication is required to access this resource",
                ((StringSchema) schema.getProperties().get("message")).getExample());
        assertEquals("/", ((StringSchema) schema.getProperties().get("request_path")).getExample());
    }

    @Test
    void testCustomizeOperationsAddsUnauthorizedResponseAndSecurity() throws NoSuchMethodException {
        Operation operation = new Operation();
        operation.setResponses(new ApiResponses());

        class ControllerWithJwt {
            public void secured(JwtAuthenticationToken token) {
            }
        }

        Method method = ControllerWithJwt.class.getDeclaredMethod("secured", JwtAuthenticationToken.class);
        HandlerMethod handlerMethod = new HandlerMethod(new ControllerWithJwt(), method);

        swaggerConfig.customizeOperations().customize(operation, handlerMethod);

        ApiResponse response = operation.getResponses().get("401");
        assertNotNull(response);
        assertEquals("Unauthorized", response.getDescription());
        assertTrue(operation.getSecurity().stream().anyMatch(req -> req.containsKey("Bearer Authentication")));
    }

    @Test
    void testServeRedoc() {
        String view = swaggerConfig.serveRedoc();
        assertEquals("redoc.html", view);
    }
}
