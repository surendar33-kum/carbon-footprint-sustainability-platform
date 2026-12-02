package com.team15.carbon.dto;

import java.time.LocalDateTime;

/**
 * Read-only view of an Organization.
 */
public record OrganizationDto(
        Long id,
        String name,
        String industry,
        String headquarters,
        LocalDateTime createdAt,
        int businessUnitCount
) {
}
