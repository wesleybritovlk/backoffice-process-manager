package com.wesleybritovlk.backofficeprocessmanager.app.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class DashboardControllerTest {

    private DashboardService service;
    private DashboardControllerImpl controller;
    private JwtAuthenticationToken authentication;

    @BeforeEach
    void setUp() {
        service = mock(DashboardService.class);
        controller = new DashboardControllerImpl(service);
        authentication = mock(JwtAuthenticationToken.class);
    }

    @Test
    void testGetDashboardData() {
        DashboardResponse dashboardResponse = new DashboardResponse(
                100,
                10,
                50,
                5,
                30,
                20);

        when(service.get()).thenReturn(dashboardResponse);

        ResponseEntity<Map<String, Object>> response = controller.get(authentication);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("data"));
        assertEquals(dashboardResponse, response.getBody().get("data"));
    }
}
