package com.team15.carbon.service;

import com.team15.carbon.exception.BusinessValidationException;
import com.team15.carbon.model.EmissionActivity;
import com.team15.carbon.model.EmissionCategory;
import com.team15.carbon.model.EmissionFactor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmissionCalculationServiceTest {

    private final EmissionCalculationService calculationService = new EmissionCalculationService();

    @Test
    void applyCalculationComputesCo2eAndHighEmissionFlag() {
        EmissionFactor diesel = new EmissionFactor(
                "DIESEL_LITER", "Diesel Fuel", EmissionCategory.FUEL, "liters", 2.68, 1200.0);

        EmissionActivity activity = new EmissionActivity();
        activity.setQuantity(500.0);

        calculationService.applyCalculation(activity, diesel);

        assertEquals(EmissionCategory.FUEL, activity.getCategory());
        assertEquals("liters", activity.getUnit());
        assertEquals(2.68, activity.getEmissionFactorApplied());
        assertEquals(1340.0, activity.getCo2eKg());
        assertEquals(1.34, activity.getCo2eMetricTons());
        assertTrue(activity.isHighEmission());
    }

    @Test
    void applyCalculationMarksNormalWhenBelowThreshold() {
        EmissionFactor electricity = new EmissionFactor(
                "ELECTRICITY_KWH", "Electricity", EmissionCategory.ELECTRICITY, "kWh", 0.82, 1500.0);

        EmissionActivity activity = new EmissionActivity();
        activity.setQuantity(1000.0);

        calculationService.applyCalculation(activity, electricity);

        assertEquals(820.0, activity.getCo2eKg());
        assertEquals(0.82, activity.getCo2eMetricTons());
        assertFalse(activity.isHighEmission());
    }

    @Test
    void applyCalculationRejectsNonPositiveQuantity() {
        EmissionFactor electricity = new EmissionFactor(
                "ELECTRICITY_KWH", "Electricity", EmissionCategory.ELECTRICITY, "kWh", 0.82, 1500.0);
        EmissionActivity activity = new EmissionActivity();
        activity.setQuantity(0.0);

        assertThrows(BusinessValidationException.class,
                () -> calculationService.applyCalculation(activity, electricity));
    }

    @Test
    void calculatePercentageChangeHandlesZeroPreviousValue() {
        assertEquals(100.0, calculationService.calculatePercentageChange(500.0, 0.0));
        assertEquals(0.0, calculationService.calculatePercentageChange(0.0, 0.0));
        assertEquals(-20.0, calculationService.calculatePercentageChange(80.0, 100.0));
    }
}
