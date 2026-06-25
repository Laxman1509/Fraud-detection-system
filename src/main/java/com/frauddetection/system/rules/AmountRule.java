package com.frauddetection.system.rules;

import com.frauddetection.system.config.RiskProperties;
import com.frauddetection.system.dto.TransactionRequest;
import org.springframework.stereotype.Component;

@Component
public class AmountRule implements FraudRule {

    private final RiskProperties riskProperties;

    public AmountRule(RiskProperties riskProperties) {
        this.riskProperties = riskProperties;
    }

    @Override
    public RuleResult apply(TransactionRequest request) {

        if (request.amount() > riskProperties.getHighAmountThreshold()) {
            return new RuleResult("High Amount", riskProperties.getHighAmountScore(), "Transaction amount is above the safe threshold");
        }

        return new RuleResult("High Amount", 0, "");
    }
}
