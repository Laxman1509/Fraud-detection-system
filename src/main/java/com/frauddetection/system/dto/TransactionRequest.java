package com.frauddetection.system.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

public record TransactionRequest(
        @NotBlank(message = "transactionId is required")
        String transactionId,
        @NotBlank(message = "userId is required")
        String userId,
        @DecimalMin(value = "0.0", inclusive = false, message = "amount must be greater than 0")
        double amount,
        @NotBlank(message = "location is required")
        String location,
        @NotBlank(message = "channel is required")
        String channel,
        @NotBlank(message = "deviceId is required")
        String deviceId
) {}
