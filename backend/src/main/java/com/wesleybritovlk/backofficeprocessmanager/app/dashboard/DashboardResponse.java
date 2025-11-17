package com.wesleybritovlk.backofficeprocessmanager.app.dashboard;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DashboardResponse")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record DashboardResponse(
        long totalEmployees,
        long newEmployees,
        long totalProcesses,
        long newProcesses,
        long completedProcesses,
        long openProcesses) {
}
