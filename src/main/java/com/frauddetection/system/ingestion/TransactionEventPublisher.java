package com.frauddetection.system.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.frauddetection.system.config.KafkaTopicProperties;
import com.frauddetection.system.dto.TransactionRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransactionEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final KafkaTopicProperties topicProperties;

    public TransactionEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            KafkaTopicProperties topicProperties
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topicProperties = topicProperties;
    }

    public void publish(TransactionRequest request) {
        try {
            String payload = objectMapper.writeValueAsString(request);
            kafkaTemplate.send(topicProperties.getTransactionTopic(), request.transactionId(), payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize transaction event", exception);
        }
    }
}
