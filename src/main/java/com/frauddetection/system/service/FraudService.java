package com.frauddetection.system.service;

import java.time.Instant;

import com.frauddetection.system.dto.AuditLogResponse;
import com.frauddetection.system.dto.TransactionRequest;
import com.frauddetection.system.dto.TransactionResponse;
import com.frauddetection.system.dto.TransactionStatusResponse;
import com.frauddetection.system.dto.TransactionSubmissionResponse;
import com.frauddetection.system.ingestion.TransactionEventPublisher;
import com.frauddetection.system.redis.TransactionStateCacheService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class FraudService {

    private final FraudScoringService fraudScoringService;
    private final AlertService alertService;
    private final AuditService auditService;
    private final TransactionEventPublisher transactionEventPublisher;
    private final TransactionStateCacheService transactionStateCacheService;

    public FraudService(
            FraudScoringService fraudScoringService,
            AlertService alertService,
            AuditService auditService,
            TransactionEventPublisher transactionEventPublisher,
            TransactionStateCacheService transactionStateCacheService
    ) {
        this.fraudScoringService = fraudScoringService;
        this.alertService = alertService;
        this.auditService = auditService;
        this.transactionEventPublisher = transactionEventPublisher;
        this.transactionStateCacheService = transactionStateCacheService;
    }

    public TransactionSubmissionResponse submit(TransactionRequest request) {
        boolean reserved = transactionStateCacheService.reserveTransaction(request.transactionId());
        if (!reserved) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "transactionId already submitted");
        }

        try {
            transactionEventPublisher.publish(request);
        } catch (RuntimeException exception) {
            transactionStateCacheService.clearTransaction(request.transactionId());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Kafka pipeline is currently unavailable");
        }

        return new TransactionSubmissionResponse(
                request.transactionId(),
                "QUEUED",
                "Transaction queued for Kafka-based fraud analysis",
                Instant.now()
        );
    }

    public TransactionResponse processQueuedTransaction(TransactionRequest request) {
        FraudAssessment assessment = fraudScoringService.assess(request);
        boolean alertRaised = alertService.shouldRaiseAlert(assessment.decision());

        auditService.save(
                request,
                assessment.score(),
                assessment.decision(),
                assessment.triggeredRules(),
                alertRaised
        );

        transactionStateCacheService.markProcessed(
                request.transactionId(),
                assessment.decision().name(),
                assessment.score(),
                alertRaised,
                assessment.triggeredRules()
        );

        return new TransactionResponse(
                assessment.decision().name(),
                assessment.score(),
                alertRaised,
                assessment.triggeredRules(),
                Instant.now()
        );
    }

    public TransactionStatusResponse getTransactionStatus(String transactionId) {
        TransactionStatusResponse cachedStatus = transactionStateCacheService.getStatus(transactionId);
        if (cachedStatus != null) {
            return cachedStatus;
        }

        AuditLogResponse auditLog = auditService.getLogByTransactionId(transactionId);
        if (auditLog == null) {
            return null;
        }

        return new TransactionStatusResponse(
                auditLog.transactionId(),
                "PROCESSED",
                auditLog.decision(),
                auditLog.score(),
                auditLog.alertRaised(),
                auditLog.triggeredRules(),
                auditLog.createdAt()
        );
    }
}
