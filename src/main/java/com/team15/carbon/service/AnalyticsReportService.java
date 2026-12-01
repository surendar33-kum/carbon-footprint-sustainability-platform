package com.team15.carbon.service;

import com.team15.carbon.dto.AnnualComparisonDto;
import com.team15.carbon.dto.DashboardSummaryDto;
import com.team15.carbon.dto.DepartmentReportDto;
import com.team15.carbon.dto.EmissionActivityDto;
import com.team15.carbon.dto.MonthlyTrendDto;
import com.team15.carbon.dto.RecommendationDto;
import com.team15.carbon.model.BusinessUnit;
import com.team15.carbon.model.EmissionActivity;
import com.team15.carbon.model.EmissionCategory;
import com.team15.carbon.repository.BusinessUnitRepository;
import com.team15.carbon.repository.EmissionActivityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Analytics and reporting service computing department breakdowns, MoM/YoY trends,
 * KPI dashboard summaries, and exportable CSV reports.
 */
@Service
@Transactional(readOnly = true)
public class AnalyticsReportService {

    private static final DateTimeFormatter MONTH_LABEL_FORMAT =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final BusinessUnitRepository businessUnitRepository;
    private final EmissionActivityRepository activityRepository;
    private final EmissionActivityService activityService;
    private final EmissionCalculationService calculationService;
    private final RecommendationEngineService recommendationEngineService;

    public AnalyticsReportService(
            BusinessUnitRepository businessUnitRepository,
            EmissionActivityRepository activityRepository,
            EmissionActivityService activityService,
            EmissionCalculationService calculationService,
            RecommendationEngineService recommendationEngineService) {
        this.businessUnitRepository = businessUnitRepository;
        this.activityRepository = activityRepository;
        this.activityService = activityService;
        this.calculationService = calculationService;
        this.recommendationEngineService = recommendationEngineService;
    }

    public List<DepartmentReportDto> getDepartmentReports() {
        List<BusinessUnit> units = businessUnitRepository.findAllByOrderByNameAsc();
        List<EmissionActivity> activities = activityRepository.findAllByOrderByActivityDateDescIdDesc();

        Map<Long, List<EmissionActivity>> byUnit = new HashMap<>();
        for (EmissionActivity activity : activities) {
            byUnit.computeIfAbsent(activity.getBusinessUnit().getId(), ignored -> new ArrayList<>()).add(activity);
        }

        return units.stream()
                .map(unit -> buildDepartmentReport(unit, byUnit.getOrDefault(unit.getId(), List.of())))
                .sorted(Comparator.comparingDouble(DepartmentReportDto::totalCo2eKg).reversed())
                .toList();
    }

    public AnnualComparisonDto getMonthlyAndAnnualComparison() {
        return getMonthlyAndAnnualComparison(YearMonth.now());
    }

    public AnnualComparisonDto getMonthlyAndAnnualComparison(YearMonth referenceMonth) {
        List<EmissionActivity> activities = activityRepository.findAllByOrderByActivityDateDescIdDesc();
        Map<YearMonth, CategoryAccumulator> monthlyBuckets = new HashMap<>();
        Map<Integer, Double> yearlyTotals = new HashMap<>();

        for (EmissionActivity activity : activities) {
            YearMonth ym = YearMonth.from(activity.getActivityDate());
            monthlyBuckets.computeIfAbsent(ym, ignored -> new CategoryAccumulator()).add(activity);
            yearlyTotals.merge(ym.getYear(), activity.getCo2eKg(), Double::sum);
        }

        List<MonthlyTrendDto> trends = new ArrayList<>();
        for (int offset = 11; offset >= 0; offset--) {
            YearMonth targetMonth = referenceMonth.minusMonths(offset);
            YearMonth prevMonth = targetMonth.minusMonths(1);
            YearMonth prevYearMonth = targetMonth.minusYears(1);

            CategoryAccumulator currentAcc = monthlyBuckets.getOrDefault(targetMonth, new CategoryAccumulator());
            double currentKg = calculationService.round(currentAcc.totalKg, 2);
            double prevMonthKg = calculationService.round(
                    monthlyBuckets.getOrDefault(prevMonth, new CategoryAccumulator()).totalKg, 2);
            double prevYearSameMonthKg = calculationService.round(
                    monthlyBuckets.getOrDefault(prevYearMonth, new CategoryAccumulator()).totalKg, 2);

            trends.add(new MonthlyTrendDto(
                    targetMonth.toString(),
                    targetMonth.format(MONTH_LABEL_FORMAT),
                    currentKg,
                    prevMonthKg,
                    calculationService.calculatePercentageChange(currentKg, prevMonthKg),
                    prevYearSameMonthKg,
                    calculationService.calculatePercentageChange(currentKg, prevYearSameMonthKg),
                    calculationService.round(currentAcc.byCategory.getOrDefault(EmissionCategory.ELECTRICITY, 0.0), 2),
                    calculationService.round(currentAcc.byCategory.getOrDefault(EmissionCategory.FUEL, 0.0), 2),
                    calculationService.round(currentAcc.byCategory.getOrDefault(EmissionCategory.TRANSPORT, 0.0), 2),
                    calculationService.round(currentAcc.byCategory.getOrDefault(EmissionCategory.OPERATIONAL, 0.0), 2)
            ));
        }

        int currentYear = referenceMonth.getYear();
        int previousYear = currentYear - 1;
        double currentYearKg = calculationService.round(yearlyTotals.getOrDefault(currentYear, 0.0), 2);
        double previousYearKg = calculationService.round(yearlyTotals.getOrDefault(previousYear, 0.0), 2);

        return new AnnualComparisonDto(
                currentYear,
                previousYear,
                currentYearKg,
                calculationService.convertKgToMetricTons(currentYearKg),
                previousYearKg,
                calculationService.convertKgToMetricTons(previousYearKg),
                calculationService.calculatePercentageChange(currentYearKg, previousYearKg),
                trends
        );
    }

    public DashboardSummaryDto getDashboardSummary() {
        List<DepartmentReportDto> departmentReports = getDepartmentReports();
        AnnualComparisonDto annualComparison = getMonthlyAndAnnualComparison();
        List<EmissionActivityDto> recentActivities = activityService.getRecentActivities();
        List<RecommendationDto> recommendations = recommendationEngineService.generateRecommendations(departmentReports);

        double totalCo2eKg = calculationService.round(
                departmentReports.stream().mapToDouble(DepartmentReportDto::totalCo2eKg).sum(), 2);
        double totalCo2eTons = calculationService.convertKgToMetricTons(totalCo2eKg);

        DepartmentReportDto topDept = departmentReports.isEmpty() ? null : departmentReports.get(0);
        String topDeptName = topDept != null && topDept.totalCo2eKg() > 0 ? topDept.departmentName() : "N/A";
        double topDeptKg = topDept != null ? topDept.totalCo2eKg() : 0.0;

        List<MonthlyTrendDto> trends = annualComparison.monthlyTrends();
        double monthlyChangePct = trends.isEmpty() ? 0.0 : trends.get(trends.size() - 1).momChangePct();

        long activeAlerts = departmentReports.stream().mapToLong(DepartmentReportDto::highEmissionCount).sum();
        long totalActivities = departmentReports.stream().mapToLong(DepartmentReportDto::activityCount).sum();

        return new DashboardSummaryDto(
                totalCo2eKg,
                totalCo2eTons,
                topDeptName,
                topDeptKg,
                monthlyChangePct,
                activeAlerts,
                totalActivities,
                departmentReports,
                annualComparison,
                recentActivities,
                recommendations
        );
    }

    public String exportSustainabilityReportCsv() {
        DashboardSummaryDto summary = getDashboardSummary();
        List<EmissionActivityDto> allActivities = activityService.getAllActivities();

        StringBuilder csv = new StringBuilder();
        csv.append("TEAM 15 - CARBON FOOTPRINT & SUSTAINABILITY PERFORMANCE REPORT\n");
        csv.append("Total CO2e (kg),Total CO2e (Metric Tons),Top Polluting Department,Monthly Change (%),Active High-Emission Alerts,Total Activities\n");
        csv.append(String.format(Locale.US, "%.2f,%.4f,%s,%.2f,%d,%d%n%n",
                summary.totalCo2eKg(),
                summary.totalCo2eMetricTons(),
                escapeCsv(summary.topPollutingDepartment()),
                summary.monthlyChangePct(),
                summary.activeHighEmissionAlerts(),
                summary.totalActivitiesLogged()));

        csv.append("DEPARTMENT-WISE EMISSION BREAKDOWN\n");
        csv.append("Department,Code,Organization,Total CO2e (kg),Total CO2e (Metric Tons),Electricity (kg),Fuel (kg),Transport (kg),Operational (kg),Activities,High-Emission Alerts,Dominant Category,Budget Utilization (%)\n");
        for (DepartmentReportDto dept : summary.departmentReports()) {
            csv.append(String.format(Locale.US, "%s,%s,%s,%.2f,%.4f,%.2f,%.2f,%.2f,%.2f,%d,%d,%s,%.1f%n",
                    escapeCsv(dept.departmentName()),
                    escapeCsv(dept.departmentCode()),
                    escapeCsv(dept.organizationName()),
                    dept.totalCo2eKg(),
                    dept.totalCo2eMetricTons(),
                    dept.electricityKg(),
                    dept.fuelKg(),
                    dept.transportKg(),
                    dept.operationalKg(),
                    dept.activityCount(),
                    dept.highEmissionCount(),
                    dept.dominantCategory().name(),
                    dept.budgetUtilizationPct()));
        }

        csv.append("\nSUSTAINABILITY RECOMMENDATIONS\n");
        csv.append("Department,Priority,Dominant Category,Share (%),Recommendation Title,Estimated Impact\n");
        for (RecommendationDto rec : summary.recommendations()) {
            csv.append(String.format(Locale.US, "%s,%s,%s,%.1f,%s,%s%n",
                    escapeCsv(rec.departmentName()),
                    rec.priority(),
                    rec.dominantCategory().name(),
                    rec.dominantCategorySharePct(),
                    escapeCsv(rec.title()),
                    escapeCsv(rec.estimatedReductionPotential())));
        }

        csv.append("\nDETAILED ACTIVITY LOG\n");
        csv.append("ID,Date,Organization,Department,Category,Activity Type,Description,Quantity,Unit,Vehicle Type,Factor (kg/unit),CO2e (kg),CO2e (Metric Tons),Status\n");
        for (EmissionActivityDto act : allActivities) {
            csv.append(String.format(Locale.US, "%d,%s,%s,%s,%s,%s,%s,%.2f,%s,%s,%.4f,%.2f,%.4f,%s%n",
                    act.id(),
                    act.activityDate(),
                    escapeCsv(act.organizationName()),
                    escapeCsv(act.businessUnitName()),
                    act.category().name(),
                    escapeCsv(act.activityType()),
                    escapeCsv(act.description()),
                    act.quantity(),
                    escapeCsv(act.unit()),
                    escapeCsv(act.vehicleType() != null ? act.vehicleType() : "-"),
                    act.emissionFactorApplied(),
                    act.co2eKg(),
                    act.co2eMetricTons(),
                    act.highEmission() ? "HIGH EMISSION" : "NORMAL"));
        }

        return csv.toString();
    }

    private DepartmentReportDto buildDepartmentReport(BusinessUnit unit, List<EmissionActivity> activities) {
        CategoryAccumulator acc = new CategoryAccumulator();
        long highEmissionCount = 0;

        for (EmissionActivity activity : activities) {
            acc.add(activity);
            if (activity.isHighEmission()) {
                highEmissionCount++;
            }
        }

        double totalKg = calculationService.round(acc.totalKg, 2);
        double electricityKg = calculationService.round(acc.byCategory.getOrDefault(EmissionCategory.ELECTRICITY, 0.0), 2);
        double fuelKg = calculationService.round(acc.byCategory.getOrDefault(EmissionCategory.FUEL, 0.0), 2);
        double transportKg = calculationService.round(acc.byCategory.getOrDefault(EmissionCategory.TRANSPORT, 0.0), 2);
        double operationalKg = calculationService.round(acc.byCategory.getOrDefault(EmissionCategory.OPERATIONAL, 0.0), 2);

        EmissionCategory dominantCategory = acc.byCategory.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(EmissionCategory.ELECTRICITY);

        // Compare latest month emissions or average monthly against monthly budget
        YearMonth currentMonth = YearMonth.now();
        double currentMonthKg = activities.stream()
                .filter(a -> YearMonth.from(a.getActivityDate()).equals(currentMonth))
                .mapToDouble(EmissionActivity::getCo2eKg)
                .sum();
        double budgetUtilizationPct = unit.getMonthlyBudgetKgCo2() > 0
                ? calculationService.round((currentMonthKg / unit.getMonthlyBudgetKgCo2()) * 100.0, 1)
                : 0.0;

        return new DepartmentReportDto(
                unit.getId(),
                unit.getName(),
                unit.getCode(),
                unit.getOrganization().getName(),
                totalKg,
                calculationService.convertKgToMetricTons(totalKg),
                electricityKg,
                fuelKg,
                transportKg,
                operationalKg,
                activities.size(),
                highEmissionCount,
                dominantCategory,
                unit.getMonthlyBudgetKgCo2(),
                budgetUtilizationPct
        );
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\"", "\"\"");
        if (sanitized.contains(",") || sanitized.contains("\"") || sanitized.contains("\n")) {
            return "\"" + sanitized + "\"";
        }
        return sanitized;
    }

    private static final class CategoryAccumulator {
        private double totalKg = 0.0;
        private final Map<EmissionCategory, Double> byCategory = new EnumMap<>(EmissionCategory.class);

        private void add(EmissionActivity activity) {
            this.totalKg += activity.getCo2eKg();
            this.byCategory.merge(activity.getCategory(), activity.getCo2eKg(), Double::sum);
        }
    }
}
