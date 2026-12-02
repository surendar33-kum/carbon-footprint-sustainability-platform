package com.team15.carbon.controller.api;

import com.team15.carbon.dto.AnnualComparisonDto;
import com.team15.carbon.dto.DashboardSummaryDto;
import com.team15.carbon.dto.DepartmentReportDto;
import com.team15.carbon.dto.RecommendationDto;
import com.team15.carbon.service.AnalyticsReportService;
import com.team15.carbon.service.RecommendationEngineService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * REST endpoints for sustainability dashboard analytics, reports, recommendations, and CSV export.
 */
@RestController
@RequestMapping("/api/reports")
public class AnalyticsRestController {

    private final AnalyticsReportService analyticsReportService;
    private final RecommendationEngineService recommendationEngineService;

    public AnalyticsRestController(
            AnalyticsReportService analyticsReportService,
            RecommendationEngineService recommendationEngineService) {
        this.analyticsReportService = analyticsReportService;
        this.recommendationEngineService = recommendationEngineService;
    }

    @GetMapping("/dashboard")
    public DashboardSummaryDto getDashboardSummary() {
        return analyticsReportService.getDashboardSummary();
    }

    @GetMapping("/departments")
    public List<DepartmentReportDto> getDepartmentReports() {
        return analyticsReportService.getDepartmentReports();
    }

    @GetMapping("/trends")
    public AnnualComparisonDto getTrends() {
        return analyticsReportService.getMonthlyAndAnnualComparison();
    }

    @GetMapping("/recommendations")
    public List<RecommendationDto> getRecommendations() {
        return recommendationEngineService.generateRecommendations(
                analyticsReportService.getDepartmentReports());
    }

    @GetMapping(value = "/export/csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportCsvReport() {
        String csv = analyticsReportService.exportSustainabilityReportCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sustainability-report.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
