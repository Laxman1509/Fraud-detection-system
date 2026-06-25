package com.frauddetection.system.rules;

import com.frauddetection.system.dto.TransactionRequest;

public interface FraudRule {

    RuleResult apply(TransactionRequest request);
}
