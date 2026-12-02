package com.team15.carbon.config;

import com.team15.carbon.model.BusinessUnit;
import com.team15.carbon.model.EmissionActivity;
import com.team15.carbon.model.EmissionCategory;
import com.team15.carbon.model.EmissionFactor;
import com.team15.carbon.model.Organization;
import com.team15.carbon.repository.BusinessUnitRepository;
import com.team15.carbon.repository.EmissionActivityRepository;
import com.team15.carbon.repository.EmissionFactorRepository;
import com.team15.carbon.repository.OrganizationRepository;
import com.team15.carbon.service.EmissionCalculationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Seeds realistic organizations, business units, configurable emission factors,
 * and 18+ months of emission activities on startup so the dashboard is immediately functional.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final OrganizationRepository organizationRepository;
    private final BusinessUnitRepository businessUnitRepository;
    private final EmissionFactorRepository emissionFactorRepository;
    private final EmissionActivityRepository activityRepository;
    private final EmissionCalculationService calculationService;

    public DataSeeder(
            OrganizationRepository organizationRepository,
            BusinessUnitRepository businessUnitRepository,
            EmissionFactorRepository emissionFactorRepository,
            EmissionActivityRepository activityRepository,
            EmissionCalculationService calculationService) {
        this.organizationRepository = organizationRepository;
        this.businessUnitRepository = businessUnitRepository;
        this.emissionFactorRepository = emissionFactorRepository;
        this.activityRepository = activityRepository;
        this.calculationService = calculationService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (organizationRepository.count() > 0) {
            return;
        }

        Organization ecoTech = organizationRepository.save(
                new Organization("EcoTech Global Industries", "Industrial Manufacturing & Tech", "Bengaluru, India"));
        Organization greenLogix = organizationRepository.save(
                new Organization("GreenLogix Enterprise Corp", "Supply Chain & Corporate Services", "Mumbai, India"));

        BusinessUnit manufacturing = businessUnitRepository.save(
                new BusinessUnit("Manufacturing", "MFG-01", "Ananya Rao", 6500.0, ecoTech));
        BusinessUnit logistics = businessUnitRepository.save(
                new BusinessUnit("Logistics", "LOG-02", "Vikram Mehta", 4800.0, greenLogix));
        BusinessUnit itOps = businessUnitRepository.save(
                new BusinessUnit("IT Operations", "ITO-03", "Priya Nair", 3200.0, ecoTech));
        BusinessUnit corporate = businessUnitRepository.save(
                new BusinessUnit("Corporate Office", "CORP-04", "Rohan Kulkarni", 2200.0, greenLogix));

        List<EmissionFactor> savedFactors = emissionFactorRepository.saveAll(List.of(
                new EmissionFactor("ELECTRICITY_KWH", "Grid Electricity Consumption", EmissionCategory.ELECTRICITY, "kWh", 0.82, 1500.0),
                new EmissionFactor("DIESEL_LITER", "Diesel Fuel Combustion", EmissionCategory.FUEL, "liters", 2.68, 1200.0),
                new EmissionFactor("PETROL_LITER", "Petrol Fuel Combustion", EmissionCategory.FUEL, "liters", 2.31, 900.0),
                new EmissionFactor("NATURAL_GAS_LITER", "Natural Gas Heating Fuel", EmissionCategory.FUEL, "liters", 2.02, 1000.0),
                new EmissionFactor("ROAD_TRANSPORT_KM", "Road Freight & Fleet Transport", EmissionCategory.TRANSPORT, "km", 0.21, 800.0),
                new EmissionFactor("PASSENGER_TRAVEL_KM", "Business Vehicle Travel", EmissionCategory.TRANSPORT, "km", 0.17, 500.0),
                new EmissionFactor("AIR_FREIGHT_KM", "Air Cargo Logistics", EmissionCategory.TRANSPORT, "km", 0.60, 1000.0),
                new EmissionFactor("OPERATIONAL_HOUR", "Heavy Machinery & Plant Operations", EmissionCategory.OPERATIONAL, "hours", 18.50, 1100.0)
        ));

        Map<String, EmissionFactor> factorMap = savedFactors.stream()
                .collect(Collectors.toMap(EmissionFactor::getActivityType, Function.identity()));

        List<EmissionActivity> activities = new ArrayList<>();
        YearMonth currentMonth = YearMonth.now();

        // Seed 12 months of current rolling window + 12 months prior year for YoY comparison
        for (int monthsAgo = 0; monthsAgo < 12; monthsAgo++) {
            YearMonth ym = currentMonth.minusMonths(monthsAgo);
            double seasonalFactor = 1.0 + ((monthsAgo % 4) * 0.06);

            // Current rolling year activities
            activities.add(createActivity(manufacturing, factorMap.get("ELECTRICITY_KWH"),
                    "Plant A Assembly Line Power", 2300.0 * seasonalFactor, null, ym.atDay(5)));
            activities.add(createActivity(manufacturing, factorMap.get("DIESEL_LITER"),
                    "Backup Generator & Furnace Diesel", 520.0 * seasonalFactor, null, ym.atDay(12)));
            activities.add(createActivity(manufacturing, factorMap.get("OPERATIONAL_HOUR"),
                    "CNC & Stamping Press Operations", 48.0 * seasonalFactor, "Industrial Press", ym.atDay(18)));

            activities.add(createActivity(logistics, factorMap.get("ROAD_TRANSPORT_KM"),
                    "Regional Distribution Fleet Hauls", 4200.0 * seasonalFactor, "Heavy Diesel Truck", ym.atDay(7)));
            activities.add(createActivity(logistics, factorMap.get("DIESEL_LITER"),
                    "Depot Forklift & Van Refueling", 390.0 * seasonalFactor, null, ym.atDay(15)));

            activities.add(createActivity(itOps, factorMap.get("ELECTRICITY_KWH"),
                    "Primary Data Center & Cooling Load", 2150.0 * seasonalFactor, null, ym.atDay(10)));
            activities.add(createActivity(itOps, factorMap.get("NATURAL_GAS_LITER"),
                    "Server Hall Dehumidification Boiler", 180.0, null, ym.atDay(20)));

            activities.add(createActivity(corporate, factorMap.get("ELECTRICITY_KWH"),
                    "HQ HVAC & Office Lighting", 1100.0 * seasonalFactor, null, ym.atDay(8)));
            activities.add(createActivity(corporate, factorMap.get("PASSENGER_TRAVEL_KM"),
                    "Client Site Visits & Commute Shuttle", 1450.0, "Hybrid Sedan", ym.atDay(22)));

            // Prior year same month baseline (slightly higher to demonstrate sustainability progress)
            YearMonth priorYm = ym.minusYears(1);
            double priorScale = seasonalFactor * 1.12;
            activities.add(createActivity(manufacturing, factorMap.get("ELECTRICITY_KWH"),
                    "Prior Year Plant A Power Baseline", 2450.0 * priorScale, null, priorYm.atDay(6)));
            activities.add(createActivity(logistics, factorMap.get("ROAD_TRANSPORT_KM"),
                    "Prior Year Regional Freight Baseline", 4600.0 * priorScale, "Heavy Diesel Truck", priorYm.atDay(11)));
            activities.add(createActivity(itOps, factorMap.get("ELECTRICITY_KWH"),
                    "Prior Year Data Center Load", 2250.0 * priorScale, null, priorYm.atDay(14)));
            activities.add(createActivity(corporate, factorMap.get("PETROL_LITER"),
                    "Prior Year Pool Fleet Petrol", 340.0 * priorScale, null, priorYm.atDay(19)));
        }

        // Add high-visibility recent events in the current month for immediate alert visibility
        LocalDate today = LocalDate.now();
        activities.add(createActivity(logistics, factorMap.get("AIR_FREIGHT_KM"),
                "Expedited Air Cargo Shipment - Emergency Restock", 2400.0, "Cargo Aircraft", today.minusDays(2)));
        activities.add(createActivity(manufacturing, factorMap.get("OPERATIONAL_HOUR"),
                "Peak-Shift Boiler & Smelting Run", 95.0, "Thermal Furnace", today.minusDays(1)));
        activities.add(createActivity(itOps, factorMap.get("ELECTRICITY_KWH"),
                "AI Training Cluster Burst Workload", 2600.0, null, today));

        activityRepository.saveAll(activities);
    }

    private EmissionActivity createActivity(
            BusinessUnit businessUnit,
            EmissionFactor factor,
            String description,
            double quantity,
            String vehicleType,
            LocalDate activityDate) {
        EmissionActivity activity = new EmissionActivity();
        activity.setBusinessUnit(businessUnit);
        activity.setActivityType(factor.getActivityType());
        activity.setDescription(description);
        activity.setQuantity(calculationService.round(quantity, 2));
        activity.setVehicleType(vehicleType);
        activity.setActivityDate(activityDate);
        calculationService.applyCalculation(activity, factor);
        return activity;
    }
}
