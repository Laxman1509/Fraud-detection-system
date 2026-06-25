package com.frauddetection.system.rules;

import com.frauddetection.system.dto.TransactionRequest;
import org.springframework.stereotype.Component;

@Component
public class ChannelRule implements FraudRule {

    @Override
    public RuleResult apply(TransactionRequest request) {
        if ("batch".equalsIgnoreCase(request.channel())) {
            return new RuleResult("Batch Channel", 10, "Batch channel transaction requires additional verification");
        }

        return new RuleResult("Batch Channel", 0, "");
    }
}
