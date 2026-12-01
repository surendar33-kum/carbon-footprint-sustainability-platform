package com.team15.carbon.dto;

import java.util.List;

/**
 * Consolidated KPI and chart data model powering the Sustainability Dashboard.
 */
public record DashboardSummaryDto(
        double totalCo2eKg,
        double totalCo2eMetricTons,
        String topPollutingDepartment,
        double topPollutingDepartmentKg,
        double monthlyChangePct,
        long activeHighEmissionAlerts,
        long totalActivitiesLogged,
        List<DepartmentReportDto> departmentReports,
        AnnualComparisonDto annualComparison,
        List<EmissionActivityDto> recentActivities,
        List<RecommendationDto> recommendations
) {
}
