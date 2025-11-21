package com.wesleybritovlk.backofficeprocessmanager.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

class ExceptionHandlerAdviceTest {

    private ExceptionHandlerAdvice advice;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        advice = new ExceptionHandlerAdvice();
        request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getRequestURI()).thenReturn("/test");
    }

    @Test
    void testHandleNotFound() {
        NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/test", null);
        ResponseEntity<ExceptionHandlerAdvice.ExceptionResponse> response = advice.handleNotFound(ex, request);
        assertEquals(404, response.getBody().status());
        assertTrue(response.getBody().message().contains("/test"));
    }

    @Test
    void testHandleMethodArgumentNotValidException() {
        BindException bindException = new BindException(new Object(), "objectName");
        bindException.addError(new ObjectError("objectName", "Invalid input"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindException);
        ResponseEntity<ExceptionHandlerAdvice.ExceptionResponse> response = advice
                .handleMethodArgumentNotValidException(ex, request);
        assertEquals(400, response.getBody().status());
        assertTrue(response.getBody().message().contains("Invalid input"));
    }

    @Test
    void testHandleResponseStatusException() {
        ResponseStatusException ex = new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
                "Bad request reason");
        ResponseEntity<ExceptionHandlerAdvice.ExceptionResponse> response = advice.handleResponseStatusException(ex,
                request);
        assertEquals(400, response.getBody().status());
        assertEquals("Bad request reason", response.getBody().message());
    }

    @Test
    void testHandleHttpMessageNotReadableException() {
        HttpInputMessage inputMessage = mock(HttpInputMessage.class);
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("not readable", inputMessage);
        ResponseEntity<ExceptionHandlerAdvice.ExceptionResponse> response = advice
                .handleHttpMessageNotReadableException(ex, request);
        assertEquals(400, response.getBody().status());
    }

    @Test
    void testHandleMissingServletRequestParameterException() {
        MissingServletRequestParameterException ex = new MissingServletRequestParameterException("param", "String");
        ResponseEntity<ExceptionHandlerAdvice.ExceptionResponse> response = advice
                .handleMissingServletRequestParameterException(ex, request);
        assertEquals(400, response.getBody().status());
        assertTrue(response.getBody().message().contains("param"));
    }

    @Test
    void testHandleUnexpectedException() {
        Throwable ex = new RuntimeException("Unexpected error");
        ResponseEntity<Object> response = advice.handleUnexpectedException(ex, request);
        ExceptionHandlerAdvice.ExceptionResponse body = (ExceptionHandlerAdvice.ExceptionResponse) response.getBody();
        assertEquals(500, body.status());
        assertEquals("Unexpected error", body.message());
    }

    @Test
    void testHandleGeneralException() {
        Exception ex = new Exception("General error");
        ResponseEntity<ExceptionHandlerAdvice.ExceptionResponse> response = advice.handleGeneralException(ex, request);
        assertEquals(403, response.getBody().status());
        assertEquals("General error", response.getBody().message());
    }

    @Test
    void testHandleConstraintViolationException() {
        ConstraintViolation<?> violation = Mockito.mock(ConstraintViolation.class);
        Mockito.when(violation.getMessage()).thenReturn("Constraint violated");
        ConstraintViolationException ex = new ConstraintViolationException(Set.of(violation));
        ResponseEntity<ExceptionHandlerAdvice.ExceptionResponse> response = advice
                .handleConstraintViolationException(ex, request);
        assertEquals(400, response.getBody().status());
        assertTrue(response.getBody().message().contains("Constraint violated"));
    }

    @Test
    void testHandleIllegalArgumentException() {
        IllegalArgumentException ex = new IllegalArgumentException("Illegal argument");
        ResponseEntity<ExceptionHandlerAdvice.ExceptionResponse> response = advice.handleIllegalArgumentException(ex,
                request);
        assertEquals(400, response.getBody().status());
        assertEquals("Illegal argument", response.getBody().message());
    }
}
