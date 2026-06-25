package com.frauddetection.system.rules;

import com.frauddetection.system.config.RiskProperties;
import com.frauddetection.system.dto.TransactionRequest;
import org.springframework.stereotype.Component;

@Component
public class DeviceRiskRule implements FraudRule {

    private final RiskProperties riskProperties;

    public DeviceRiskRule(RiskProperties riskProperties) {
        this.riskProperties = riskProperties;
    }

    @Override
    public RuleResult apply(TransactionRequest request) {
        String deviceId = request.deviceId().toLowerCase();

        if (deviceId.startsWith("temp") || deviceId.startsWith("unknown") || deviceId.length() < 6) {
            return new RuleResult("Risky Device", riskProperties.getRiskyDeviceScore(), "Transaction uses a temporary or untrusted device identifier");
        }

        return new RuleResult("Risky Device", 0, "");
    }
}
