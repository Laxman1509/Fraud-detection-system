package com.frauddetection.system.service;

import java.util.List;

import com.frauddetection.system.dto.FraudDecision;

public record FraudAssessment(
        double score,
        FraudDecision decision,
        List<String> triggeredRules
) {
}
