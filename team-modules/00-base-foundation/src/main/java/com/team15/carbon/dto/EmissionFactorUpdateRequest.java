package com.team15.carbon.dto;

import jakarta.validation.constraints.Positive;

/**
 * Request payload to update configurable emission factor and high-emission threshold values.
 */
public class EmissionFactorUpdateRequest {

    @Positive(message = "Emission factor must be greater than zero")
    private double factorKgCo2PerUnit;

    @Positive(message = "High-emission threshold must be greater than zero")
    private double highEmissionThresholdKg;

    private boolean recalculateExisting;

    public EmissionFactorUpdateRequest() {
    }

    public EmissionFactorUpdateRequest(double factorKgCo2PerUnit, double highEmissionThresholdKg, boolean recalculateExisting) {
        this.factorKgCo2PerUnit = factorKgCo2PerUnit;
        this.highEmissionThresholdKg = highEmissionThresholdKg;
        this.recalculateExisting = recalculateExisting;
    }

    public double getFactorKgCo2PerUnit() {
        return factorKgCo2PerUnit;
    }

    public void setFactorKgCo2PerUnit(double factorKgCo2PerUnit) {
        this.factorKgCo2PerUnit = factorKgCo2PerUnit;
    }

    public double getHighEmissionThresholdKg() {
        return highEmissionThresholdKg;
    }

    public void setHighEmissionThresholdKg(double highEmissionThresholdKg) {
        this.highEmissionThresholdKg = highEmissionThresholdKg;
    }

    public boolean isRecalculateExisting() {
        return recalculateExisting;
    }

    public void setRecalculateExisting(boolean recalculateExisting) {
        this.recalculateExisting = recalculateExisting;
    }
}
