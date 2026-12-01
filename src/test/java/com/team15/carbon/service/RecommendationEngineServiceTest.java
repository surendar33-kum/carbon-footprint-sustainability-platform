package com.team15.carbon.service;

import com.team15.carbon.dto.DepartmentReportDto;
import com.team15.carbon.dto.RecommendationDto;
import com.team15.carbon.model.EmissionCategory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendationEngineServiceTest {

    private final RecommendationEngineService recommendationEngineService =
            new RecommendationEngineService(new EmissionCalculationService());

    @Test
    void generateRecommendationsMatchesDominantCategoryAndPriority() {
        DepartmentReportDto logistics = new DepartmentReportDto(
                2L, "Logistics", "LOG-02", "GreenLogix",
                5000.0, 5.0, 200.0, 800.0, 4000.0, 0.0,
                10, 2, EmissionCategory.TRANSPORT, 4800.0, 85.0);

        DepartmentReportDto office = new DepartmentReportDto(
                4L, "Corporate Office", "CORP-04", "GreenLogix",
                1000.0, 1.0, 550.0, 150.0, 300.0, 0.0,
                5, 0, EmissionCategory.ELECTRICITY, 2200.0, 45.0);

        List<RecommendationDto> results = recommendationEngineService.generateRecommendations(List.of(logistics, office));

        assertEquals(2, results.size());
        assertEquals("HIGH", results.get(0).priority());
        assertEquals(EmissionCategory.TRANSPORT, results.get(0).dominantCategory());
        assertEquals(80.0, results.get(0).dominantCategorySharePct());
        assertTrue(results.get(0).title().contains("EV/Hybrid"));

        assertEquals("LOW", results.get(1).priority());
        assertEquals(EmissionCategory.ELECTRICITY, results.get(1).dominantCategory());
    }
}
