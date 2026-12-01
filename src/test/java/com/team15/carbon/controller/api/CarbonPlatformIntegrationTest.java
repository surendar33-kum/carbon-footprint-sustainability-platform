package com.team15.carbon.controller.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CarbonPlatformIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void indexPageAndSeededReadEndpointsReturn200() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Team 15")));

        mockMvc.perform(get("/api/reports/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCo2eKg", greaterThan(0.0)))
                .andExpect(jsonPath("$.departmentReports", hasSize(4)))
                .andExpect(jsonPath("$.annualComparison.monthlyTrends", hasSize(12)))
                .andExpect(jsonPath("$.recommendations", hasSize(4)));

        mockMvc.perform(get("/api/reports/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(get("/api/organizations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/business-units"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(get("/api/activities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());

        mockMvc.perform(get("/api/emission-factors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)));

        mockMvc.perform(get("/api/reports/export/csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("sustainability-report.csv")))
                .andExpect(content().string(containsString("TEAM 15 - CARBON FOOTPRINT")));
    }

    @Test
    void createBusinessUnitLogActivitiesAndUpdateFactorWorkflow() throws Exception {
        MvcResult orgResult = mockMvc.perform(get("/api/organizations"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode orgs = objectMapper.readTree(orgResult.getResponse().getContentAsString());
        long orgId = orgs.get(0).get("id").asLong();

        String buPayload = objectMapper.writeValueAsString(Map.of(
                "organizationId", orgId,
                "name", "R&D Lab",
                "code", "RND-99",
                "managerName", "Kavya Sharma",
                "monthlyBudgetKgCo2", 3500.0
        ));

        MvcResult buResult = mockMvc.perform(post("/api/business-units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("RND-99"))
                .andReturn();
        long buId = objectMapper.readTree(buResult.getResponse().getContentAsString()).get("id").asLong();

        String energyPayload = objectMapper.writeValueAsString(Map.of(
                "businessUnitId", buId,
                "activityType", "ELECTRICITY_KWH",
                "description", "Cleanroom HVAC Test",
                "quantity", 2000.0,
                "activityDate", LocalDate.now().toString()
        ));

        mockMvc.perform(post("/api/activities/energy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(energyPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.co2eKg").value(1640.0))
                .andExpect(jsonPath("$.highEmission").value(true));

        String transportPayload = objectMapper.writeValueAsString(Map.of(
                "businessUnitId", buId,
                "activityType", "ROAD_TRANSPORT_KM",
                "vehicleType", "Electric Van",
                "description", "Supplier Sample Delivery",
                "quantity", 300.0,
                "activityDate", LocalDate.now().toString()
        ));

        mockMvc.perform(post("/api/activities/transport")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transportPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.co2eKg").value(63.0))
                .andExpect(jsonPath("$.highEmission").value(false));

        MvcResult factorsResult = mockMvc.perform(get("/api/emission-factors"))
                .andExpect(status().isOk())
                .andReturn();
        long firstFactorId = objectMapper.readTree(factorsResult.getResponse().getContentAsString()).get(0).get("id").asLong();

        String factorUpdatePayload = objectMapper.writeValueAsString(Map.of(
                "factorKgCo2PerUnit", 0.75,
                "highEmissionThresholdKg", 1400.0,
                "recalculateExisting", false
        ));

        mockMvc.perform(put("/api/emission-factors/" + firstFactorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(factorUpdatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.factorKgCo2PerUnit").value(0.75));
    }

    @Test
    void invalidEnergyRequestReturns400ValidationError() throws Exception {
        String badPayload = objectMapper.writeValueAsString(Map.of(
                "businessUnitId", 1L,
                "activityType", "ROAD_TRANSPORT_KM",
                "description", "Invalid category for energy endpoint",
                "quantity", 100.0,
                "activityDate", LocalDate.now().toString()
        ));

        mockMvc.perform(post("/api/activities/energy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
