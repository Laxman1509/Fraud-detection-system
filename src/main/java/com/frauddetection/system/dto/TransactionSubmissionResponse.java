package com.frauddetection.system.dto;

import java.time.Instant;

public record TransactionSubmissionResponse(
        String transactionId,
        String status,
        String message,
        Instant queuedAt
) {
}
