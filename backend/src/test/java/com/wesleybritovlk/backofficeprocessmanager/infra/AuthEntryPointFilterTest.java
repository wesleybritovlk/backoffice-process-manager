package com.wesleybritovlk.backofficeprocessmanager.infra;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

class AuthEntryPointFilterTest {

    private AuthEntryPointFilter filter;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private AuthenticationException authException;
    private StringWriter writer;

    @BeforeEach
    void setUp() throws Exception {
        filter = new AuthEntryPointFilter();
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        authException = Mockito.mock(AuthenticationException.class);
        writer = new StringWriter();

        Mockito.when(request.getRequestURI()).thenReturn("/secure");
        Mockito.when(authException.getMessage()).thenReturn("Unauthorized access");
        Mockito.when(response.getWriter()).thenReturn(new PrintWriter(writer));
    }

    @Test
    void testCommenceWritesUnauthorizedResponse() throws Exception {
        filter.commence(request, response, authException);

        Mockito.verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        Mockito.verify(response).setContentType("application/json");

        String output = writer.toString();
        assertNotNull(output);
        assertTrue(output.contains("Unauthorized access"));
        assertTrue(output.contains("/secure"));
        assertTrue(output.contains("401"));
        assertTrue(output.contains("Unauthorized"));
    }
}
