package com.team15.carbon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating an Organization.
 */
public class OrganizationRequest {

    @NotBlank(message = "Organization name is required")
    @Size(max = 120, message = "Organization name must not exceed 120 characters")
    private String name;

    @NotBlank(message = "Industry is required")
    @Size(max = 100, message = "Industry must not exceed 100 characters")
    private String industry;

    @NotBlank(message = "Headquarters location is required")
    @Size(max = 120, message = "Headquarters must not exceed 120 characters")
    private String headquarters;

    public OrganizationRequest() {
    }

    public OrganizationRequest(String name, String industry, String headquarters) {
        this.name = name;
        this.industry = industry;
        this.headquarters = headquarters;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getHeadquarters() {
        return headquarters;
    }

    public void setHeadquarters(String headquarters) {
        this.headquarters = headquarters;
    }
}
