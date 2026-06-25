package com.frauddetection.system.dto;

import java.time.Instant;
import java.util.List;

public record AuditLogResponse(
        String transactionId,
        String userId,
        double amount,
        String location,
        String channel,
        String deviceId,
        double score,
        String decision,
        boolean alertRaised,
        List<String> triggeredRules,
        Instant createdAt
) {
}
