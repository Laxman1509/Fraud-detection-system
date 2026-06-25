package com.frauddetection.system.dto;

import java.time.Instant;
import java.util.List;

public record TransactionStatusResponse(
        String transactionId,
        String status,
        String decision,
        Double score,
        boolean alertRaised,
        List<String> triggeredRules,
        Instant updatedAt
) {
}
