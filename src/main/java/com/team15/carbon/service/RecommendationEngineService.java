package com.team15.carbon.service;

import com.team15.carbon.dto.DepartmentReportDto;
import com.team15.carbon.dto.RecommendationDto;
import com.team15.carbon.model.EmissionCategory;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Rule-based sustainability recommendation engine generating tailored reduction actions
 * based on each department's highest-emitting category and alert profile.
 */
@Service
public class RecommendationEngineService {

    private record RecommendationTemplate(
            String title,
            String actionSummary,
            String estimatedReductionPotential
    ) {
    }

    private static final Map<EmissionCategory, RecommendationTemplate> CATEGORY_RULES =
            new EnumMap<>(EmissionCategory.class);

    static {
        CATEGORY_RULES.put(EmissionCategory.ELECTRICITY, new RecommendationTemplate(
                "Transition Grid Load to Renewables & Smart HVAC Controls",
                "Install automated occupancy/HVAC scheduling, retrofit legacy lighting to LED, and procure a Solar PPA or green tariff to cut scope-2 electricity emissions.",
                "18% - 28% CO2e reduction"
        ));
        CATEGORY_RULES.put(EmissionCategory.FUEL, new RecommendationTemplate(
                "Electrify Heating & Optimize Stationary Fuel Burn",
                "Replace diesel backup generators and gas boilers with electric heat pumps or biodiesel blends, and schedule preventive burner efficiency tuning.",
                "20% - 32% CO2e reduction"
        ));
        CATEGORY_RULES.put(EmissionCategory.TRANSPORT, new RecommendationTemplate(
                "Optimize Logistics Routing & Transition Fleet to EV/Hybrid",
                "Consolidate freight loads, enforce telematics eco-driving speed profiles, shift short-haul routes to electric vans, and replace air cargo with rail/sea where lead times allow.",
                "15% - 25% CO2e reduction"
        ));
        CATEGORY_RULES.put(EmissionCategory.OPERATIONAL, new RecommendationTemplate(
                "Reduce Machinery Idle Time & Capture Waste Heat",
                "Implement automated equipment shutoff during off-shift windows, deploy variable frequency drives (VFDs) on motors, and integrate waste-heat recovery loops.",
                "12% - 22% CO2e reduction"
        ));
    }

    private final EmissionCalculationService calculationService;

    public RecommendationEngineService(EmissionCalculationService calculationService) {
        this.calculationService = calculationService;
    }

    /**
     * Evaluates aggregated department emission reports and produces prioritized recommendations.
     */
    public List<RecommendationDto> generateRecommendations(List<DepartmentReportDto> departmentReports) {
        return departmentReports.stream()
                .filter(report -> report.totalCo2eKg() > 0.0)
                .map(this::buildDepartmentRecommendation)
                .toList();
    }

    private RecommendationDto buildDepartmentRecommendation(DepartmentReportDto report) {
        EmissionCategory dominant = report.dominantCategory();
        double dominantKg = extractCategoryTotal(report, dominant);
        double sharePct = calculationService.round((dominantKg / report.totalCo2eKg()) * 100.0, 1);

        RecommendationTemplate template = CATEGORY_RULES.getOrDefault(
                dominant,
                CATEGORY_RULES.get(EmissionCategory.ELECTRICITY));

        String priority = determinePriority(report, sharePct);
        String rationale = String.format(
                "%s accounts for %.1f%% (%.1f kg CO2e) of %s's total footprint with %d high-emission alert(s).",
                dominant.getDisplayName(),
                sharePct,
                dominantKg,
                report.departmentName(),
                report.highEmissionCount()
        );

        return new RecommendationDto(
                report.businessUnitId(),
                report.departmentName(),
                dominant,
                sharePct,
                priority,
                template.title(),
                template.actionSummary(),
                template.estimatedReductionPotential(),
                rationale
        );
    }

    private double extractCategoryTotal(DepartmentReportDto report, EmissionCategory category) {
        return switch (category) {
            case ELECTRICITY -> report.electricityKg();
            case FUEL -> report.fuelKg();
            case TRANSPORT -> report.transportKg();
            case OPERATIONAL -> report.operationalKg();
        };
    }

    private String determinePriority(DepartmentReportDto report, double dominantSharePct) {
        if (report.highEmissionCount() >= 2 || report.budgetUtilizationPct() >= 100.0 || dominantSharePct >= 60.0) {
            return "HIGH";
        }
        if (report.highEmissionCount() == 1 || report.budgetUtilizationPct() >= 75.0) {
            return "MEDIUM";
        }
        return "LOW";
    }
}
