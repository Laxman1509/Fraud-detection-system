package com.frauddetection.system.dto;

import java.time.Instant;
import java.util.List;

public record TransactionResponse(
        String decision,
        double score,
        boolean alertRaised,
        List<String> triggeredRules,
        Instant processedAt
) {}
