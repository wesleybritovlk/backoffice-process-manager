package com.wesleybritovlk.backofficeprocessmanager.app.comment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort.Direction;

class CommentRequestTest {

    @Test
    void testPageWithValidValues() {
        UUID processId = UUID.randomUUID();
        CommentRequest.Page page = new CommentRequest.Page(1, 20, Direction.ASC, processId);

        assertEquals(1, page.page());
        assertEquals(20, page.size());
        assertEquals(Direction.ASC, page.direction());
        assertEquals(processId, page.processId());
    }

    @Test
    void testPageWithNullValuesDefaultsApplied() {
        CommentRequest.Page page = new CommentRequest.Page(null, null, null, null);

        assertEquals(0, page.page(), "Default page should be 0");
        assertEquals(10, page.size(), "Default size should be 10");
        assertEquals(Direction.DESC, page.direction(), "Default direction should be DESC");
        assertNull(page.processId(), "ProcessId should remain null");
    }

    @Test
    void testPageWithNegativePageDefaultsToZero() {
        CommentRequest.Page page = new CommentRequest.Page(-5, 15, Direction.ASC, null);

        assertEquals(0, page.page(), "Negative page should default to 0");
        assertEquals(15, page.size());
        assertEquals(Direction.ASC, page.direction());
    }

    @Test
    void testPageWithZeroSizeDefaultsToTen() {
        CommentRequest.Page page = new CommentRequest.Page(2, 0, Direction.ASC, null);

        assertEquals(2, page.page());
        assertEquals(10, page.size(), "Size <= 0 should default to 10");
        assertEquals(Direction.ASC, page.direction());
    }
}
