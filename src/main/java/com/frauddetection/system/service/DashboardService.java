package com.frauddetection.system.service;

import java.util.LinkedHashMap;
import java.util.Map;

import com.frauddetection.system.audit.AuditLogRepository;
import com.frauddetection.system.config.RiskProperties;
import com.frauddetection.system.dto.DashboardOverviewResponse;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final AuditLogRepository auditLogRepository;
    private final RiskProperties riskProperties;

    public DashboardService(AuditLogRepository auditLogRepository, RiskProperties riskProperties) {
        this.auditLogRepository = auditLogRepository;
        this.riskProperties = riskProperties;
    }

    public DashboardOverviewResponse getOverview() {
        Map<String, Double> thresholds = new LinkedHashMap<>();
        thresholds.put("allowMax", 39.0);
        thresholds.put("stepUpMax", 74.0);
        thresholds.put("blockMin", 75.0);
        thresholds.put("highAmount", riskProperties.getHighAmountThreshold());
        thresholds.put("velocityLimit", (double) riskProperties.getVelocityThreshold());

        Map<String, String> stack = new LinkedHashMap<>();
        stack.put("backend", "Spring Boot 3 + Java 21");
        stack.put("frontend", "React + Vite + Bootstrap");
        stack.put("database", "PostgreSQL");
        stack.put("cache", "Redis");
        stack.put("stream", "Kafka");

        return new DashboardOverviewResponse(
                "Fraud Detection System",
                "Hybrid rule-driven transaction risk analysis for academic project demonstration",
                Math.toIntExact(auditLogRepository.count()),
                auditLogRepository.countByDecision("ALLOW"),
                auditLogRepository.countByDecision("STEP_UP"),
                auditLogRepository.countByDecision("BLOCK"),
                thresholds,
                stack
        );
    }
}
