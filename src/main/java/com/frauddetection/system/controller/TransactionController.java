package com.frauddetection.system.controller;

import java.util.List;

import com.frauddetection.system.dto.AuditLogResponse;
import com.frauddetection.system.dto.TransactionRequest;
import com.frauddetection.system.dto.TransactionStatusResponse;
import com.frauddetection.system.dto.TransactionSubmissionResponse;
import com.frauddetection.system.service.AuditService;
import com.frauddetection.system.service.FraudService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final FraudService fraudService;
    private final AuditService auditService;

    public TransactionController(FraudService fraudService, AuditService auditService) {
        this.fraudService = fraudService;
        this.auditService = auditService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TransactionSubmissionResponse processTransaction(@Valid @RequestBody TransactionRequest request) {
        return fraudService.submit(request);
    }

    @GetMapping("/status/{transactionId}")
    public TransactionStatusResponse getTransactionStatus(@PathVariable String transactionId) {
        TransactionStatusResponse status = fraudService.getTransactionStatus(transactionId);
        if (status == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction status not found");
        }
        return status;
    }

    @GetMapping("/audit-logs")
    public List<AuditLogResponse> getRecentAuditLogs() {
        return auditService.getRecentLogs();
    }

    @GetMapping("/audit-logs/{transactionId}")
    public AuditLogResponse getAuditLog(@PathVariable String transactionId) {
        AuditLogResponse auditLog = auditService.getLogByTransactionId(transactionId);
        if (auditLog == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction audit log not found");
        }
        return auditLog;
    }
}
