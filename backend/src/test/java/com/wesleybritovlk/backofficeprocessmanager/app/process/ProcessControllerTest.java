package com.wesleybritovlk.backofficeprocessmanager.app.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class ProcessControllerTest {

    private ProcessService service;
    private ProcessControllerImpl controller;
    private JwtAuthenticationToken authentication;

    @BeforeEach
    void setUp() {
        service = mock(ProcessService.class);
        controller = new ProcessControllerImpl(service);
        authentication = mock(JwtAuthenticationToken.class);
    }

    @Test
    void testCreate() {
        ProcessRequest.Create request = new ProcessRequest.Create("Title", "Description", ProcessEnum.Urgency.HIGH);
        ProcessResponse.Process process = new ProcessResponse.Process(
                UUID.randomUUID(), UUID.randomUUID(), "creator",
                UUID.randomUUID(), "updater", "Title", "Description",
                ProcessEnum.Status.OPEN, ProcessEnum.Urgency.HIGH,
                Instant.now(), Instant.now());

        when(service.create(authentication, request)).thenReturn(process);

        ResponseEntity<Map<String, Object>> response = controller.create(authentication, request);

        assertEquals(201, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Process created successfully", response.getBody().get("message"));
        assertEquals(process, response.getBody().get("data"));
    }

    @Test
    void testGetOne() {
        UUID processId = UUID.randomUUID();
        ProcessResponse.Process process = new ProcessResponse.Process(
                processId, UUID.randomUUID(), "creator",
                UUID.randomUUID(), "updater", "Title", "Description",
                ProcessEnum.Status.OPEN, ProcessEnum.Urgency.LOW,
                Instant.now(), Instant.now());

        when(service.getOne(processId)).thenReturn(process);

        ResponseEntity<Map<String, Object>> response = controller.getOne(authentication, processId);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("data"));
        assertEquals(process, response.getBody().get("data"));
    }

    @Test
    void testGetAll() {
        ProcessRequest.Page pageRequest = new ProcessRequest.Page(0, 10, ProcessEnum.Status.OPEN,
                ProcessEnum.Urgency.HIGH, "search", org.springframework.data.domain.Sort.Direction.DESC);
        var process = new ProcessResponse.Process(
                UUID.randomUUID(), UUID.randomUUID(), "creator",
                UUID.randomUUID(), "updater", "Title", "Description",
                ProcessEnum.Status.OPEN, ProcessEnum.Urgency.HIGH,
                Instant.now(), Instant.now());

        org.springframework.data.domain.Page<ProcessResponse.Process> page = new org.springframework.data.domain.PageImpl<>(
                java.util.List.of(process));

        when(service.getAll(pageRequest)).thenReturn(page);

        ResponseEntity<Map<String, Object>> response = controller.getAll(authentication, pageRequest);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("data"));
        assertEquals(java.util.List.of(process), response.getBody().get("data"));
    }

    @Test
    void testUpdate() {
        ProcessRequest.Update request = new ProcessRequest.Update(UUID.randomUUID(), ProcessEnum.Status.CANCELLED,
                ProcessEnum.Urgency.MEDIUM);
        ProcessResponse.Process updated = new ProcessResponse.Process(
                request.id(), UUID.randomUUID(), "creator",
                UUID.randomUUID(), "updater", "Updated Title", "Updated Description",
                request.status(), request.urgency(),
                Instant.now(), Instant.now());

        when(service.update(authentication, request)).thenReturn(updated);

        ResponseEntity<Map<String, Object>> response = controller.update(authentication, request);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Process updated successfully", response.getBody().get("message"));
        assertEquals(updated, response.getBody().get("data"));
    }

    @Test
    void testDelete() {
        UUID processId = UUID.randomUUID();
        doNothing().when(service).delete(authentication, processId);

        ResponseEntity<Map<String, Object>> response = controller.delete(authentication, processId);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody().containsKey("message"));
        assertEquals("Process deleted successfully", response.getBody().get("message"));
    }
}
