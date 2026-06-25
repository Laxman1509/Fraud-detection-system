package com.frauddetection.system.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import com.frauddetection.system.dto.DashboardOverviewResponse;
import com.frauddetection.system.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    void shouldReturnOverview() throws Exception {
        when(dashboardService.getOverview()).thenReturn(new DashboardOverviewResponse(
                "Fraud Detection System",
                "Hybrid rule-driven transaction risk analysis for academic project demonstration",
                12,
                5,
                4,
                3,
                Map.of("allowMax", 39.0, "stepUpMax", 74.0, "blockMin", 75.0),
                Map.of("backend", "Spring Boot 3 + Java 21")
        ));

        mockMvc.perform(get("/api/v1/dashboard/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectName").value("Fraud Detection System"))
                .andExpect(jsonPath("$.totalAudits").value(12))
                .andExpect(jsonPath("$.blockCount").value(3));
    }
}
