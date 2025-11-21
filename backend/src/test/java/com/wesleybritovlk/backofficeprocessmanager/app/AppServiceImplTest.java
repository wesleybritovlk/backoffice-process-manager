package com.wesleybritovlk.backofficeprocessmanager.app;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import javax.sql.DataSource;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class AppServiceImplTest {

    private DataSource dataSource;
    private AppServiceImpl service;

    @BeforeEach
    void setUp() {
        dataSource = mock(DataSource.class);
        service = new AppServiceImpl(dataSource);
        ReflectionTestUtils.setField(service, "appName", "Backoffice Task Tracker");
        ReflectionTestUtils.setField(service, "appVersion", "1.0.0");
        ReflectionTestUtils.setField(service, "appDescription", "Sistema de gestão de processos");
    }

    @Test
    void testGet_withDatabaseUp() throws Exception {
        Connection connection = mock(Connection.class);
        when(dataSource.getConnection()).thenReturn(connection);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://localhost:8080/"));

        AppResponse response = service.get(request);

        assertEquals("Backoffice Task Tracker", response.name());
        assertEquals("1.0.0", response.version());
        assertEquals("Sistema de gestão de processos", response.description());
        assertEquals("http://localhost:8080/docs", response.docSwagger());
        assertEquals("http://localhost:8080/redoc", response.docRedoc());
        assertEquals("UP", response.api());
        assertEquals("UP", response.database());
    }

    @Test
    void testGet_withDatabaseDown() throws Exception {
        when(dataSource.getConnection()).thenThrow(new RuntimeException("DB error"));
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://localhost:8080/"));
        AppResponse response = service.get(request);
        assertEquals("DOWN", response.database());
        assertEquals("UP", response.api());
    }

    @Test
    void testGet_withDatabaseDownInsideAsyncCatch() throws Exception {
        Connection connection = mock(Connection.class);
        when(dataSource.getConnection()).thenReturn(connection);
        doThrow(new RuntimeException("DB close error")).when(connection).close();

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://localhost:8080/"));

        AppResponse response = service.get(request);

        assertEquals("DOWN", response.database());
        assertEquals("UP", response.api());
    }

}
