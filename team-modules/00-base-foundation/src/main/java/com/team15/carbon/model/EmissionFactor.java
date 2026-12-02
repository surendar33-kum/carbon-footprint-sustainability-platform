package com.team15.carbon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Configurable emission factor and high-emission threshold definition stored in the database.
 */
@Entity
@Table(name = "emission_factors")
public class EmissionFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String activityType;

    @Column(nullable = false, length = 120)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EmissionCategory category;

    @Column(nullable = false, length = 30)
    private String unit;

    @Column(nullable = false)
    private double factorKgCo2PerUnit;

    @Column(nullable = false)
    private double highEmissionThresholdKg;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public EmissionFactor() {
    }

    public EmissionFactor(
            String activityType,
            String displayName,
            EmissionCategory category,
            String unit,
            double factorKgCo2PerUnit,
            double highEmissionThresholdKg) {
        this.activityType = activityType;
        this.displayName = displayName;
        this.category = category;
        this.unit = unit;
        this.factorKgCo2PerUnit = factorKgCo2PerUnit;
        this.highEmissionThresholdKg = highEmissionThresholdKg;
    }

    @PrePersist
    @PreUpdate
    void touchUpdatedAt() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public EmissionCategory getCategory() {
        return category;
    }

    public void setCategory(EmissionCategory category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
