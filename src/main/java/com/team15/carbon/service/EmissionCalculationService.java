package com.team15.carbon.service;

import com.team15.carbon.exception.BusinessValidationException;
import com.team15.carbon.model.EmissionActivity;
import com.team15.carbon.model.EmissionFactor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pure calculation engine for converting activity quantities into CO2e (kg & metric tons)
 * and evaluating configurable high-emission alert thresholds.
 */
@Service
public class EmissionCalculationService {

    private static final double KG_PER_METRIC_TON = 1000.0;

    /**
     * Applies the emission factor and threshold to populate calculated fields on an activity.
     */
    public void applyCalculation(EmissionActivity activity, EmissionFactor factor) {
        if (activity.getQuantity() <= 0) {
            throw new BusinessValidationException("Activity quantity must be greater than zero.");
        }
        double co2eKg = calculateCo2eKg(activity.getQuantity(), factor.getFactorKgCo2PerUnit());
        double co2eMetricTons = convertKgToMetricTons(co2eKg);
        boolean highEmission = isHighEmission(co2eKg, factor.getHighEmissionThresholdKg());

        activity.setCategory(factor.getCategory());
        activity.setUnit(factor.getUnit());
        activity.setEmissionFactorApplied(factor.getFactorKgCo2PerUnit());
        activity.setCo2eKg(co2eKg);
        activity.setCo2eMetricTons(co2eMetricTons);
        activity.setHighEmission(highEmission);
    }

    public double calculateCo2eKg(double quantity, double factorKgCo2PerUnit) {
        return round(quantity * factorKgCo2PerUnit, 2);
    }

    public double convertKgToMetricTons(double co2eKg) {
        return round(co2eKg / KG_PER_METRIC_TON, 4);
    }

    public boolean isHighEmission(double co2eKg, double thresholdKg) {
        return co2eKg > thresholdKg;
    }

    public double calculatePercentageChange(double currentValue, double previousValue) {
        if (previousValue <= 0.0) {
            return currentValue > 0.0 ? 100.0 : 0.0;
        }
        return round(((currentValue - previousValue) / previousValue) * 100.0, 2);
    }

    public double round(double value, int scale) {
        return BigDecimal.valueOf(value)
                .setScale(scale, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
