package com.frauddetection.system.service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import com.frauddetection.system.audit.AuditLog;
import com.frauddetection.system.audit.AuditLogRepository;
import com.frauddetection.system.dto.AuditLogResponse;
import com.frauddetection.system.dto.FraudDecision;
import com.frauddetection.system.dto.TransactionRequest;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void save(TransactionRequest request, double score, FraudDecision decision, List<String> triggeredRules, boolean alertRaised) {
        AuditLog auditLog = new AuditLog();
        auditLog.setTransactionId(request.transactionId());
        auditLog.setUserId(request.userId());
        auditLog.setAmount(request.amount());
        auditLog.setLocation(request.location());
        auditLog.setChannel(request.channel());
        auditLog.setDeviceId(request.deviceId());
        auditLog.setScore(score);
        auditLog.setDecision(decision.name());
        auditLog.setTriggeredRules(String.join(", ", triggeredRules));
        auditLog.setAlertRaised(alertRaised);
        auditLog.setCreatedAt(Instant.now());
        auditLogRepository.save(auditLog);
    }

    public List<AuditLogResponse> getRecentLogs() {
        return auditLogRepository.findTop20ByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AuditLogResponse getLogByTransactionId(String transactionId) {
        return auditLogRepository.findByTransactionId(transactionId)
                .map(this::mapToResponse)
                .orElse(null);
    }

    private AuditLogResponse mapToResponse(AuditLog auditLog) {
        return new AuditLogResponse(
                auditLog.getTransactionId(),
                auditLog.getUserId(),
                auditLog.getAmount(),
                auditLog.getLocation(),
                auditLog.getChannel(),
                auditLog.getDeviceId(),
                auditLog.getScore(),
                auditLog.getDecision(),
                auditLog.isAlertRaised(),
                Stream.of(auditLog.getTriggeredRules().split(", "))
                        .filter(rule -> !rule.isBlank())
                        .toList(),
                auditLog.getCreatedAt()
        );
    }
}
