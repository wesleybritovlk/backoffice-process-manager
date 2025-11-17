package com.wesleybritovlk.backofficeprocessmanager.app.dashboard;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessEnum;
import com.wesleybritovlk.backofficeprocessmanager.app.process.ProcessPolicy;
import com.wesleybritovlk.backofficeprocessmanager.app.user.UserPolicy;

import lombok.RequiredArgsConstructor;
import lombok.val;
import lombok.extern.slf4j.Slf4j;

public interface DashboardService {
    DashboardResponse get();
}

@Slf4j
@Service
@RequiredArgsConstructor
class DashboardServiceImpl implements DashboardService {
    private final ProcessPolicy processPolicy;
    private final UserPolicy userPolicy;

    @Override
    public DashboardResponse get() {
        val totalEmployees = userPolicy.getCountUsers();
        val now = LocalDate.now();
        val newEmployees = userPolicy.getCountUsersByDateRange(now.minusDays(30), now);
        val totalProcesses = processPolicy.getCountProcesses();
        val newProcesses = processPolicy.getCountProcessesByDateRange(now.minusDays(30), now);
        val completedProcesses = processPolicy.getCountProcessesByStatus(ProcessEnum.Status.COMPLETED);
        val openProcesses = processPolicy.getCountProcessesByStatus(ProcessEnum.Status.OPEN);
        return new DashboardResponse(
                totalEmployees, newEmployees,
                totalProcesses, newProcesses,
                completedProcesses, openProcesses);
    }
}
