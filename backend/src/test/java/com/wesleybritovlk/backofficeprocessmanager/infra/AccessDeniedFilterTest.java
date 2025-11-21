package com.wesleybritovlk.backofficeprocessmanager.infra;

import com.wesleybritovlk.backofficeprocessmanager.core.CommonResource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

class AccessDeniedFilterTest {

    private AccessDeniedFilter filter;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private AccessDeniedException accessDeniedException;
    private StringWriter writer;

    @BeforeEach
    void setUp() throws Exception {
        filter = new AccessDeniedFilter();
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        accessDeniedException = new AccessDeniedException("Forbidden access");
        writer = new StringWriter();

        Mockito.when(request.getRequestURI()).thenReturn("/secure");
        Mockito.when(response.getWriter()).thenReturn(new PrintWriter(writer));
    }

    @Test
    void testHandleWritesForbiddenResponse() throws Exception {
        filter.handle(request, response, accessDeniedException);

        Mockito.verify(response).setStatus(HttpStatus.FORBIDDEN.value());
        Mockito.verify(response).setContentType("application/json");

        String output = writer.toString();
        assertNotNull(output);
        assertTrue(output.contains("Forbidden access"));
        assertTrue(output.contains("/secure"));
        assertTrue(output.contains("403"));
        assertTrue(output.contains("Forbidden"));
    }
}
