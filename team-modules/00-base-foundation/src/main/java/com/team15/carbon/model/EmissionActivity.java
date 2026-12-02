package com.team15.carbon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Logged carbon-emitting activity (electricity, fuel, transport, or operational) for a business unit.
 */
@Entity
@Table(name = "emission_activities")
public class EmissionActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_unit_id", nullable = false)
    private BusinessUnit businessUnit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EmissionCategory category;

    @Column(nullable = false, length = 60)
    private String activityType;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false)
    private double quantity;

    @Column(nullable = false, length = 30)
    private String unit;

    @Column(length = 80)
    private String vehicleType;

    @Column(nullable = false)
    private LocalDate activityDate;

    @Column(nullable = false)
    private double emissionFactorApplied;

    @Column(nullable = false)
    private double co2eKg;

    @Column(nullable = false)
    private double co2eMetricTons;

    @Column(nullable = false)
    private boolean highEmission;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public EmissionActivity() {
    }

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BusinessUnit getBusinessUnit() {
        return businessUnit;
    }

    public void setBusinessUnit(BusinessUnit businessUnit) {
        this.businessUnit = businessUnit;
    }

    public EmissionCategory getCategory() {
        return category;
    }

    public void setCategory(EmissionCategory category) {
        this.category = category;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public LocalDate getActivityDate() {
        return activityDate;
    }

    public void setActivityDate(LocalDate activityDate) {
        this.activityDate = activityDate;
    }

    public double getEmissionFactorApplied() {
        return emissionFactorApplied;
    }

    public void setEmissionFactorApplied(double emissionFactorApplied) {
        this.emissionFactorApplied = emissionFactorApplied;
    }

    public double getCo2eKg() {
        return co2eKg;
    }

    public void setCo2eKg(double co2eKg) {
        this.co2eKg = co2eKg;
    }

    public double getCo2eMetricTons() {
        return co2eMetricTons;
    }

    public void setCo2eMetricTons(double co2eMetricTons) {
        this.co2eMetricTons = co2eMetricTons;
    }

    public boolean isHighEmission() {
        return highEmission;
    }

    public void setHighEmission(boolean highEmission) {
        this.highEmission = highEmission;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
