package com.wesleybritovlk.backofficeprocessmanager.app.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProcessMapperTest {

    private ProcessMapper mapper;

    @BeforeEach
    void setup() {
        mapper = new ProcessMapperImpl();
    }

    @Test
    void testToEntityFromCreate() {
        UUID createdBy = UUID.randomUUID();
        ProcessRequest.Create request = new ProcessRequest.Create("Title", "Description", ProcessEnum.Urgency.HIGH);

        ProcessEntity entity = mapper.toEntity(request, ProcessEnum.Status.OPEN, createdBy);

        assertNotNull(entity);
        assertEquals("Title", entity.getTitle());
        assertEquals("Description", entity.getDescription());
        assertEquals(ProcessEnum.Status.OPEN, entity.getStatus());
        assertEquals(ProcessEnum.Urgency.HIGH, entity.getUrgency());
        assertEquals(createdBy, entity.getCreatedBy());
    }

    @Test
    void testHelperToEntityUpdatesFields() {
        UUID id = UUID.randomUUID();
        UUID createdBy = UUID.randomUUID();
        UUID updatedBy = UUID.randomUUID();
        Instant now = Instant.now();

        ProcessEntity original = ProcessEntity.builder()
                .id(id)
                .createdBy(createdBy)
                .updatedBy(null)
                .title("Title")
                .description("Description")
                .status(ProcessEnum.Status.OPEN)
                .urgency(ProcessEnum.Urgency.LOW)
                .expiresAt(now.plusSeconds(3600))
                .createdAt(now)
                .updatedAt(now)
                .deletedAt(null)
                .build();

        ProcessRequest.Update updateRequest = new ProcessRequest.Update(id, ProcessEnum.Status.CANCELLED,
                ProcessEnum.Urgency.HIGH);

        ProcessEntity updated = mapper.toEntity(original, updateRequest, updatedBy);

        assertEquals(id, updated.getId());
        assertEquals(createdBy, updated.getCreatedBy());
        assertEquals(updatedBy, updated.getUpdatedBy());
        assertEquals("Title", updated.getTitle());
        assertEquals("Description", updated.getDescription());
        assertEquals(ProcessEnum.Status.CANCELLED, updated.getStatus());
        assertEquals(ProcessEnum.Urgency.HIGH, updated.getUrgency());
        assertEquals(original.getExpiresAt(), updated.getExpiresAt());
        assertEquals(original.getCreatedAt(), updated.getCreatedAt());
        assertEquals(original.getUpdatedAt(), updated.getUpdatedAt());
        assertNull(updated.getDeletedAt());
    }

    @Test
    void testHelperToEntityKeepsUrgencyWhenNull() {
        UUID id = UUID.randomUUID();
        UUID createdBy = UUID.randomUUID();
        UUID updatedBy = UUID.randomUUID();
        Instant now = Instant.now();

        ProcessEntity original = ProcessEntity.builder()
                .id(id)
                .createdBy(createdBy)
                .title("Title")
                .description("Description")
                .status(ProcessEnum.Status.OPEN)
                .urgency(ProcessEnum.Urgency.MEDIUM)
                .expiresAt(now.plusSeconds(3600))
                .createdAt(now)
                .updatedAt(now)
                .deletedAt(null)
                .build();

        ProcessRequest.Update updateRequest = new ProcessRequest.Update(id, ProcessEnum.Status.CANCELLED, null);

        ProcessEntity updated = mapper.toEntity(original, updateRequest, updatedBy);

        assertEquals(ProcessEnum.Status.CANCELLED, updated.getStatus());
        assertEquals(ProcessEnum.Urgency.MEDIUM, updated.getUrgency(),
                "Urgency should remain original when update request urgency is null");
    }

    @Test
    void testToResponse() {
        UUID id = UUID.randomUUID();
        UUID createdBy = UUID.randomUUID();
        UUID updatedBy = UUID.randomUUID();
        Instant now = Instant.now();

        ProcessEntity entity = ProcessEntity.builder()
                .id(id)
                .createdBy(createdBy)
                .updatedBy(updatedBy)
                .title("Title")
                .description("Description")
                .status(ProcessEnum.Status.OPEN)
                .urgency(ProcessEnum.Urgency.HIGH)
                .createdAt(now)
                .updatedAt(now)
                .build();

        ProcessResponse.Process response = mapper.toResponse(entity, "Creator Name", "Updater Name");

        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals(createdBy, response.createdBy());
        assertEquals("Creator Name", response.createdByName());
        assertEquals(updatedBy, response.updatedBy());
        assertEquals("Updater Name", response.updatedByName());
        assertEquals("Title", response.title());
        assertEquals("Description", response.description());
        assertEquals(ProcessEnum.Status.OPEN, response.status());
        assertEquals(ProcessEnum.Urgency.HIGH, response.urgency());
        assertEquals(now, response.createdAt());
        assertEquals(now, response.updatedAt());
    }
}
