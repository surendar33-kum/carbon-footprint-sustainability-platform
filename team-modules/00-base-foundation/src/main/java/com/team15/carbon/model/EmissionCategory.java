package com.team15.carbon.model;

/**
 * High-level emission source categories tracked across business units.
 */
public enum EmissionCategory {
    ELECTRICITY("Electricity"),
    FUEL("Fuel Combustion"),
    TRANSPORT("Transportation"),
    OPERATIONAL("Operational Activities");

    private final String displayName;

    EmissionCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
