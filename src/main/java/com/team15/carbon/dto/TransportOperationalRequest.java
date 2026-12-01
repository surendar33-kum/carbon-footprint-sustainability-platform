package com.team15.carbon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Request payload for logging transportation distance (km) with vehicle type, or operational activities.
 */
public class TransportOperationalRequest {

    @NotNull(message = "Business unit is required")
    private Long businessUnitId;

    @NotBlank(message = "Activity type is required")
    private String activityType;

    @Size(max = 80, message = "Vehicle type must not exceed 80 characters")
    private String vehicleType;

    @NotBlank(message = "Description is required")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @Positive(message = "Distance or operational units must be greater than zero")
    private double quantity;

    @NotNull(message = "Activity date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate activityDate;

    public TransportOperationalRequest() {
    }

    public TransportOperationalRequest(
            Long businessUnitId,
            String activityType,
            String vehicleType,
            String description,
            double quantity,
            LocalDate activityDate) {
        this.businessUnitId = businessUnitId;
        this.activityType = activityType;
        this.vehicleType = vehicleType;
        this.description = description;
        this.quantity = quantity;
        this.activityDate = activityDate;
    }

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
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

    public LocalDate getActivityDate() {
        return activityDate;
    }

    public void setActivityDate(LocalDate activityDate) {
        this.activityDate = activityDate;
    }
}
