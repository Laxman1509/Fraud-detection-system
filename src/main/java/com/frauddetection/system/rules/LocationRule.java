package com.frauddetection.system.rules;

import com.frauddetection.system.config.RiskProperties;
import com.frauddetection.system.dto.TransactionRequest;
import org.springframework.stereotype.Component;

@Component
public class LocationRule implements FraudRule {

    private final RiskProperties riskProperties;

    public LocationRule(RiskProperties riskProperties) {
        this.riskProperties = riskProperties;
    }

    @Override
    public RuleResult apply(TransactionRequest request) {

        if (!request.location().equalsIgnoreCase("India")) {
            return new RuleResult("Foreign Location", riskProperties.getForeignLocationScore(), "Transaction originated outside the primary operating region");
        }

        return new RuleResult("Foreign Location", 0, "");
    }
}
