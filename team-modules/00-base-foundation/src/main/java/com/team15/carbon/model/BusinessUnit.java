package com.team15.carbon.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a department or business unit inside an organization (e.g., Manufacturing, Logistics).
 */
@Entity
@Table(name = "business_units")
public class BusinessUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String managerName;

    @Column(nullable = false)
    private double monthlyBudgetKgCo2;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @OneToMany(mappedBy = "businessUnit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EmissionActivity> activities = new ArrayList<>();

    public BusinessUnit() {
    }

    public BusinessUnit(String name, String code, String managerName, double monthlyBudgetKgCo2, Organization organization) {
        this.name = name;
        this.code = code;
        this.managerName = managerName;
        this.monthlyBudgetKgCo2 = monthlyBudgetKgCo2;
        this.organization = organization;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public List<EmissionActivity> getActivities() {
        return activities;
    }

    public void setActivities(List<EmissionActivity> activities) {
        this.activities = activities;
    }
}
