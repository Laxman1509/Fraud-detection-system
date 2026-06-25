package com.frauddetection.system.redis;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import com.frauddetection.system.dto.TransactionStatusResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransactionStateCacheService {

    private static final Duration TTL = Duration.ofDays(1);

    private final StringRedisTemplate redisTemplate;

    public TransactionStateCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean reserveTransaction(String transactionId) {
        Boolean stored = redisTemplate.opsForValue().setIfAbsent(stateKey(transactionId), "QUEUED", TTL);
        if (Boolean.TRUE.equals(stored)) {
            redisTemplate.opsForValue().set(timestampKey(transactionId), Instant.now().toString(), TTL);
        }
        return Boolean.TRUE.equals(stored);
    }

    public void markProcessed(String transactionId, String decision, double score, boolean alertRaised, List<String> triggeredRules) {
        redisTemplate.opsForValue().set(stateKey(transactionId), "PROCESSED", TTL);
        redisTemplate.opsForValue().set(decisionKey(transactionId), decision, TTL);
        redisTemplate.opsForValue().set(scoreKey(transactionId), String.valueOf(score), TTL);
        redisTemplate.opsForValue().set(alertKey(transactionId), String.valueOf(alertRaised), TTL);
        redisTemplate.opsForValue().set(rulesKey(transactionId), String.join("||", triggeredRules), TTL);
        redisTemplate.opsForValue().set(timestampKey(transactionId), Instant.now().toString(), TTL);
    }

    public void markFailed(String transactionId) {
        redisTemplate.opsForValue().set(stateKey(transactionId), "FAILED", TTL);
        redisTemplate.opsForValue().set(timestampKey(transactionId), Instant.now().toString(), TTL);
    }

    public void clearTransaction(String transactionId) {
        redisTemplate.delete(List.of(
                stateKey(transactionId),
                decisionKey(transactionId),
                scoreKey(transactionId),
                alertKey(transactionId),
                rulesKey(transactionId),
                timestampKey(transactionId)
        ));
    }

    public TransactionStatusResponse getStatus(String transactionId) {
        String status = redisTemplate.opsForValue().get(stateKey(transactionId));
        if (status == null) {
            return null;
        }

        String decision = redisTemplate.opsForValue().get(decisionKey(transactionId));
        String score = redisTemplate.opsForValue().get(scoreKey(transactionId));
        String alert = redisTemplate.opsForValue().get(alertKey(transactionId));
        String rules = redisTemplate.opsForValue().get(rulesKey(transactionId));
        String timestamp = redisTemplate.opsForValue().get(timestampKey(transactionId));

        return new TransactionStatusResponse(
                transactionId,
                status,
                decision,
                score == null ? null : Double.valueOf(score),
                Boolean.parseBoolean(alert),
                rules == null || rules.isBlank() ? List.of() : List.of(rules.split("\\|\\|")),
                timestamp == null ? null : Instant.parse(timestamp)
        );
    }

    private String stateKey(String transactionId) {
        return "fraud:txn:" + transactionId + ":state";
    }

    private String decisionKey(String transactionId) {
        return "fraud:txn:" + transactionId + ":decision";
    }

    private String scoreKey(String transactionId) {
        return "fraud:txn:" + transactionId + ":score";
    }

    private String alertKey(String transactionId) {
        return "fraud:txn:" + transactionId + ":alert";
    }

    private String rulesKey(String transactionId) {
        return "fraud:txn:" + transactionId + ":rules";
    }

    private String timestampKey(String transactionId) {
        return "fraud:txn:" + transactionId + ":timestamp";
    }
}
