package com.team15.carbon.dto;

import com.team15.carbon.model.EmissionCategory;

/**
 * Rule-based sustainability recommendation tailored to a department's highest-emitting category.
 */
public record RecommendationDto(
        Long businessUnitId,
        String departmentName,
        EmissionCategory dominantCategory,
        double dominantCategorySharePct,
        String priority,
        String title,
        String actionSummary,
        String estimatedReductionPotential,
        String rationale
) {
}
