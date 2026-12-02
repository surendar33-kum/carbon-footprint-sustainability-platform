package com.team15.carbon.dto;

import java.util.List;

/**
 * Annual comparison summary alongside monthly trend series.
 */
public record AnnualComparisonDto(
        int currentYear,
        int previousYear,
        double currentYearCo2eKg,
        double currentYearCo2eMetricTons,
        double previousYearCo2eKg,
        double previousYearCo2eMetricTons,
        double yoyChangePct,
        List<MonthlyTrendDto> monthlyTrends
) {
}
