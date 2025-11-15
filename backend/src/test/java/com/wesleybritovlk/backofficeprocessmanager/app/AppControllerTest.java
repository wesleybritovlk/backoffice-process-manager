package com.wesleybritovlk.backofficeprocessmanager.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import jakarta.servlet.http.HttpServletRequest;

class AppControllerTest {

    private AppService service;
    private AppController controller;

    @BeforeEach
    void setUp() {
        service = mock(AppService.class);
        controller = new AppController(service);
    }

    @Test
    void testGetReturnsOkResponse() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        AppResponse mockResponse = new AppResponse(
                "Backoffice Task Tracker",
                "1.0.0",
                "Sistema de gestão de processos",
                "http://localhost:8080/docs",
                "http://localhost:8080/redoc",
                "UP",
                "UP");
        when(service.get(request)).thenReturn(mockResponse);

        ResponseEntity<Map<String, Object>> responseEntity = controller.get(request);

        assertEquals(200, responseEntity.getStatusCode().value());
        Map<String, Object> body = responseEntity.getBody();
        AppResponse data = (AppResponse) body.get("data");
        assertEquals("Backoffice Task Tracker", data.name());
        assertEquals("1.0.0", data.version());
        assertEquals("Sistema de gestão de processos", data.description());
        assertEquals("http://localhost:8080/docs", data.docSwagger());
        assertEquals("http://localhost:8080/redoc", data.docRedoc());
        assertEquals("UP", data.api());
        assertEquals("UP", data.database());
    }
}
