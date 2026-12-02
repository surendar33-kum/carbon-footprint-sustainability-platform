package com.team15.carbon.dto;

import com.team15.carbon.model.EmissionCategory;

import java.time.LocalDate;

/**
 * Read-only view of a logged emission activity with calculated CO2e and high-emission status.
 */
public record EmissionActivityDto(
        Long id,
        Long businessUnitId,
        String businessUnitName,
        String organizationName,
        EmissionCategory category,
        String categoryDisplayName,
        String activityType,
        String description,
        double quantity,
        String unit,
        String vehicleType,
        LocalDate activityDate,
        double emissionFactorApplied,
        double co2eKg,
        double co2eMetricTons,
        boolean highEmission
) {
}
