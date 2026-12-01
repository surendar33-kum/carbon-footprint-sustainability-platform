package com.team15.carbon.dto;

/**
 * Month-over-month and year-over-year emission comparison point for a calendar month.
 */
public record MonthlyTrendDto(
        String yearMonth,
        String monthLabel,
        double totalCo2eKg,
        double previousMonthCo2eKg,
        double momChangePct,
        double previousYearSameMonthCo2eKg,
        double yoyChangePct,
        double electricityKg,
        double fuelKg,
        double transportKg,
        double operationalKg
) {
}
