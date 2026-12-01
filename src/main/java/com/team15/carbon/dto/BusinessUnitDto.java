package com.team15.carbon.dto;

/**
 * Read-only view of a Business Unit / Department.
 */
public record BusinessUnitDto(
        Long id,
        Long organizationId,
        String organizationName,
        String name,
        String code,
        String managerName,
        double monthlyBudgetKgCo2
) {
}
