package com.frauddetection.system.dto;

import java.util.Map;

public record DashboardOverviewResponse(
        String projectName,
        String projectTagline,
        int totalAudits,
        long allowCount,
        long stepUpCount,
        long blockCount,
        Map<String, Double> thresholds,
        Map<String, String> stack
) {
}
