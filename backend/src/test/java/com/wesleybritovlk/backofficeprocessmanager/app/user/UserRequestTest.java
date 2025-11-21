package com.wesleybritovlk.backofficeprocessmanager.app.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort.Direction;

class UserRequestTest {

    @Test
    void testPageWithValidValues() {
        UserRequest.Page page = new UserRequest.Page(2, 25, Direction.ASC, "searchTerm");

        assertEquals(2, page.page());
        assertEquals(25, page.size());
        assertEquals(Direction.ASC, page.direction());
        assertEquals("searchTerm", page.search());
    }

    @Test
    void testPageDefaultsWhenNullValues() {
        UserRequest.Page page = new UserRequest.Page(null, null, null, null);

        assertEquals(0, page.page(), "Default page should be 0");
        assertEquals(10, page.size(), "Default size should be 10");
        assertEquals(Direction.DESC, page.direction(), "Default direction should be DESC");
        assertNull(page.search(), "Search should remain null");
    }

    @Test
    void testPageNegativePageDefaultsToZero() {
        UserRequest.Page page = new UserRequest.Page(-3, 15, Direction.ASC, "search");

        assertEquals(0, page.page(), "Negative page should default to 0");
        assertEquals(15, page.size());
        assertEquals(Direction.ASC, page.direction());
        assertEquals("search", page.search());
    }

    @Test
    void testPageZeroOrNegativeSizeDefaultsToTen() {
        UserRequest.Page pageZero = new UserRequest.Page(1, 0, Direction.ASC, "search");
        UserRequest.Page pageNegative = new UserRequest.Page(1, -5, Direction.ASC, "search");

        assertEquals(10, pageZero.size(), "Size of 0 should default to 10");
        assertEquals(10, pageNegative.size(), "Negative size should default to 10");
    }

    @Test
    void testPageDirectionDefaultsToDesc() {
        UserRequest.Page page = new UserRequest.Page(1, 20, null, "search");

        assertEquals(Direction.DESC, page.direction(), "Null direction should default to DESC");
    }
}
