package com.team15.carbon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating a Business Unit / Department.
 */
public class BusinessUnitRequest {

    @NotNull(message = "Organization ID is required")
    private Long organizationId;

    @NotBlank(message = "Business unit name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Business unit code is required")
    @Size(max = 30, message = "Code must not exceed 30 characters")
    private String code;

    @NotBlank(message = "Manager name is required")
    @Size(max = 100, message = "Manager name must not exceed 100 characters")
    private String managerName;

    @Positive(message = "Monthly CO2 budget must be greater than zero")
    private double monthlyBudgetKgCo2;

    public BusinessUnitRequest() {
    }

    public BusinessUnitRequest(Long organizationId, String name, String code, String managerName, double monthlyBudgetKgCo2) {
        this.organizationId = organizationId;
        this.name = name;
        this.code = code;
        this.managerName = managerName;
        this.monthlyBudgetKgCo2 = monthlyBudgetKgCo2;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public double getMonthlyBudgetKgCo2() {
        return monthlyBudgetKgCo2;
    }

    public void setMonthlyBudgetKgCo2(double monthlyBudgetKgCo2) {
        this.monthlyBudgetKgCo2 = monthlyBudgetKgCo2;
    }
}
