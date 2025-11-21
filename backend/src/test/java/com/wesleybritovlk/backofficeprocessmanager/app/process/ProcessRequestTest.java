package com.wesleybritovlk.backofficeprocessmanager.app.process;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort.Direction;

class ProcessRequestTest {

    @Test
    void testPageWithValidValues() {
        ProcessRequest.Page page = new ProcessRequest.Page(
                2,
                25,
                ProcessEnum.Status.OPEN,
                ProcessEnum.Urgency.HIGH,
                "searchTerm",
                Direction.ASC);

        assertEquals(2, page.page());
        assertEquals(25, page.size());
        assertEquals(ProcessEnum.Status.OPEN, page.status());
        assertEquals(ProcessEnum.Urgency.HIGH, page.urgency());
        assertEquals("searchTerm", page.search());
        assertEquals(Direction.ASC, page.direction());
    }

    @Test
    void testPageDefaultsWhenNullValues() {
        ProcessRequest.Page page = new ProcessRequest.Page(null, null, null, null, null, null);

        assertEquals(0, page.page(), "Default page should be 0");
        assertEquals(10, page.size(), "Default size should be 10");
        assertEquals(Direction.DESC, page.direction(), "Default direction should be DESC");
        assertNull(page.status());
        assertNull(page.urgency());
        assertNull(page.search());
    }

    @Test
    void testPageNegativePageDefaultsToZero() {
        ProcessRequest.Page page = new ProcessRequest.Page(-5, 15, ProcessEnum.Status.CANCELLED,
                ProcessEnum.Urgency.LOW,
                "search", Direction.ASC);

        assertEquals(0, page.page(), "Negative page should default to 0");
        assertEquals(15, page.size());
        assertEquals(ProcessEnum.Status.CANCELLED, page.status());
        assertEquals(ProcessEnum.Urgency.LOW, page.urgency());
        assertEquals("search", page.search());
        assertEquals(Direction.ASC, page.direction());
    }

    @Test
    void testPageZeroOrNegativeSizeDefaultsToTen() {
        ProcessRequest.Page pageZero = new ProcessRequest.Page(1, 0, ProcessEnum.Status.OPEN,
                ProcessEnum.Urgency.MEDIUM, "search", Direction.ASC);
        ProcessRequest.Page pageNegative = new ProcessRequest.Page(1, -10, ProcessEnum.Status.OPEN,
                ProcessEnum.Urgency.MEDIUM, "search", Direction.ASC);

        assertEquals(10, pageZero.size(), "Size of 0 should default to 10");
        assertEquals(10, pageNegative.size(), "Negative size should default to 10");
    }

    @Test
    void testPageDirectionDefaultsToDesc() {
        ProcessRequest.Page page = new ProcessRequest.Page(1, 20, ProcessEnum.Status.OPEN, ProcessEnum.Urgency.HIGH,
                "search", null);

        assertEquals(Direction.DESC, page.direction(), "Null direction should default to DESC");
    }
}
