package com.wesleybritovlk.backofficeprocessmanager.app.dashboard;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessEnum;
import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;

class DashboardServiceTest {

    private ProcessPolicy processPolicy;
    private UserPolicy userPolicy;
    private DashboardServiceImpl service;

    @BeforeEach
    void setup() {
        processPolicy = mock(ProcessPolicy.class);
        userPolicy = mock(UserPolicy.class);
        service = new DashboardServiceImpl(processPolicy, userPolicy);
    }

    @Test
    void getDashboardSuccess() {
        when(userPolicy.getCountUsers()).thenReturn(10L);
        when(userPolicy.getCountUsersByDateRange(any(LocalDate.class), any(LocalDate.class))).thenReturn(2L);
        when(processPolicy.getCountProcesses()).thenReturn(20L);
        when(processPolicy.getCountProcessesByDateRange(any(LocalDate.class), any(LocalDate.class))).thenReturn(5L);
        when(processPolicy.getCountProcessesByStatus(ProcessEnum.Status.COMPLETED)).thenReturn(7L);
        when(processPolicy.getCountProcessesByStatus(ProcessEnum.Status.OPEN)).thenReturn(8L);

        DashboardResponse response = service.get();

        assertEquals(10L, response.totalEmployees());
        assertEquals(2L, response.newEmployees());
        assertEquals(20L, response.totalProcesses());
        assertEquals(5L, response.newProcesses());
        assertEquals(7L, response.completedProcesses());
        assertEquals(8L, response.openProcesses());
    }
}
