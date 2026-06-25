package com.frauddetection.system.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.frauddetection.system.dto.TransactionRequest;
import com.frauddetection.system.redis.TransactionStateCacheService;
import com.frauddetection.system.service.FraudService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventConsumer {

    private final ObjectMapper objectMapper;
    private final FraudService fraudService;
    private final TransactionStateCacheService transactionStateCacheService;

    public TransactionEventConsumer(
            ObjectMapper objectMapper,
            FraudService fraudService,
            TransactionStateCacheService transactionStateCacheService
    ) {
        this.objectMapper = objectMapper;
        this.fraudService = fraudService;
        this.transactionStateCacheService = transactionStateCacheService;
    }

    @KafkaListener(topics = "${app.kafka.transaction-topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(String payload) {
        try {
            TransactionRequest request = objectMapper.readValue(payload, TransactionRequest.class);
            fraudService.processQueuedTransaction(request);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to deserialize transaction event", exception);
        } catch (RuntimeException exception) {
            tryMarkFailed(payload);
            throw exception;
        }
    }

    private void tryMarkFailed(String payload) {
        try {
            TransactionRequest request = objectMapper.readValue(payload, TransactionRequest.class);
            transactionStateCacheService.markFailed(request.transactionId());
        } catch (Exception ignored) {
        }
    }
}
