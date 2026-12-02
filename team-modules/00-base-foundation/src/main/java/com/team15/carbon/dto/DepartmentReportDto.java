package com.team15.carbon.dto;

import com.team15.carbon.model.EmissionCategory;

/**
 * Aggregated emissions summary for a single department / business unit.
 */
public record DepartmentReportDto(
        Long businessUnitId,
        String departmentName,
        String departmentCode,
        String organizationName,
        double totalCo2eKg,
        double totalCo2eMetricTons,
        double electricityKg,
        double fuelKg,
        double transportKg,
        double operationalKg,
        long activityCount,
        long highEmissionCount,
        EmissionCategory dominantCategory,
        double monthlyBudgetKgCo2,
        double budgetUtilizationPct
) {
}
