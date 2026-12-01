package com.team15.carbon.dto;

import com.team15.carbon.model.EmissionCategory;

import java.time.LocalDateTime;

/**
 * Read-only view of a configurable Emission Factor.
 */
public record EmissionFactorDto(
        Long id,
        String activityType,
        String displayName,
        EmissionCategory category,
        String unit,
        double factorKgCo2PerUnit,
        double highEmissionThresholdKg,
        LocalDateTime updatedAt
) {
}
