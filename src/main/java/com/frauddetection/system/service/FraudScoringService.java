package com.frauddetection.system.service;

import java.util.ArrayList;
import java.util.List;

import com.frauddetection.system.config.RiskProperties;
import com.frauddetection.system.dto.FraudDecision;
import com.frauddetection.system.dto.TransactionRequest;
import com.frauddetection.system.redis.RiskProfileCacheService;
import com.frauddetection.system.rules.FraudRule;
import com.frauddetection.system.rules.RuleResult;
import org.springframework.stereotype.Service;

@Service
public class FraudScoringService {

    private final List<FraudRule> rules;
    private final RiskProfileCacheService riskProfileCacheService;
    private final RiskProperties riskProperties;

    public FraudScoringService(List<FraudRule> rules, RiskProfileCacheService riskProfileCacheService, RiskProperties riskProperties) {
        this.rules = rules;
        this.riskProfileCacheService = riskProfileCacheService;
        this.riskProperties = riskProperties;
    }

    public FraudAssessment assess(TransactionRequest request) {
        double score = 0;
        List<String> triggeredRules = new ArrayList<>();

        for (FraudRule rule : rules) {
            RuleResult result = rule.apply(request);
            score += result.score();
            if (result.triggered()) {
                triggeredRules.add(result.reason());
            }
        }

        int velocity = riskProfileCacheService.incrementUserVelocity(request.userId());
        if (velocity > riskProperties.getVelocityThreshold()) {
            score += riskProperties.getVelocityScore();
            triggeredRules.add("User transaction velocity is above the configured threshold");
        }

        String lastUserLocation = riskProfileCacheService.getLastUserLocation(request.userId());
        String lastDeviceLocation = riskProfileCacheService.getLastDeviceLocation(request.deviceId());
        if ((lastUserLocation != null && !lastUserLocation.equalsIgnoreCase(request.location()))
                || (lastDeviceLocation != null && !lastDeviceLocation.equalsIgnoreCase(request.location()))) {
            score += riskProperties.getLocationChangeScore();
            triggeredRules.add("Transaction location differs from recent user or device activity");
        }

        if (request.amount() > riskProperties.getHighAmountThreshold() && !"India".equalsIgnoreCase(request.location())) {
            score += 10;
            triggeredRules.add("Combined high amount and foreign location increased the ML-style risk score");
        }

        riskProfileCacheService.rememberProfile(request.userId(), request.deviceId(), request.location());
        score = Math.min(score, 100);

        return new FraudAssessment(score, decide(score), triggeredRules);
    }

    private FraudDecision decide(double score) {
        if (score < 40) {
            return FraudDecision.ALLOW;
        }
        if (score < 75) {
            return FraudDecision.STEP_UP;
        }
        return FraudDecision.BLOCK;
    }
}
