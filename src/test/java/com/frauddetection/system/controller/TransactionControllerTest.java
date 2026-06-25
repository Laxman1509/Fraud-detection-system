package com.frauddetection.system.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import com.frauddetection.system.dto.AuditLogResponse;
import com.frauddetection.system.dto.TransactionStatusResponse;
import com.frauddetection.system.dto.TransactionSubmissionResponse;
import com.frauddetection.system.service.AuditService;
import com.frauddetection.system.service.FraudService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FraudService fraudService;

    @MockitoBean
    private AuditService auditService;

    @Test
    void shouldProcessTransaction() throws Exception {
        TransactionSubmissionResponse response = new TransactionSubmissionResponse(
                "TXN-1001",
                "QUEUED",
                "Transaction queued for Kafka-based fraud analysis",
                Instant.parse("2026-04-22T17:00:00Z")
        );
        when(fraudService.submit(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "transactionId": "TXN-1001",
                                  "userId": "USER-01",
                                  "amount": 62000,
                                  "location": "USA",
                                  "channel": "web",
                                  "deviceId": "temp123"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.transactionId").value("TXN-1001"))
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andExpect(jsonPath("$.message").value("Transaction queued for Kafka-based fraud analysis"));
    }

    @Test
    void shouldRejectInvalidTransactionRequest() throws Exception {
        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "transactionId": "",
                                  "userId": "",
                                  "amount": 0,
                                  "location": "",
                                  "channel": "",
                                  "deviceId": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldReturnTransactionStatus() throws Exception {
        when(fraudService.getTransactionStatus("TXN-1001")).thenReturn(
                new TransactionStatusResponse(
                        "TXN-1001",
                        "PROCESSED",
                        "BLOCK",
                        80.0,
                        true,
                        List.of("Transaction amount is above the safe threshold"),
                        Instant.parse("2026-04-22T17:00:00Z")
                )
        );

        mockMvc.perform(get("/api/v1/transactions/status/TXN-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("TXN-1001"))
                .andExpect(jsonPath("$.status").value("PROCESSED"))
                .andExpect(jsonPath("$.decision").value("BLOCK"));
    }

    @Test
    void shouldReturnRecentAuditLogs() throws Exception {
        when(auditService.getRecentLogs()).thenReturn(List.of(
                new AuditLogResponse(
                        "TXN-1001",
                        "USER-01",
                        62000,
                        "USA",
                        "web",
                        "temp123",
                        80,
                        "BLOCK",
                        true,
                        List.of("Transaction amount is above the safe threshold"),
                        Instant.parse("2026-04-22T17:00:00Z")
                )
        ));

        mockMvc.perform(get("/api/v1/transactions/audit-logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transactionId").value("TXN-1001"))
                .andExpect(jsonPath("$[0].decision").value("BLOCK"))
                .andExpect(jsonPath("$[0].alertRaised").value(true));
    }

    @Test
    void shouldReturnAuditLogByTransactionId() throws Exception {
        when(auditService.getLogByTransactionId("TXN-1001")).thenReturn(
                new AuditLogResponse(
                        "TXN-1001",
                        "USER-01",
                        62000,
                        "USA",
                        "web",
                        "temp123",
                        80,
                        "BLOCK",
                        true,
                        List.of("Transaction amount is above the safe threshold"),
                        Instant.parse("2026-04-22T17:00:00Z")
                )
        );

        mockMvc.perform(get("/api/v1/transactions/audit-logs/TXN-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").value("TXN-1001"))
                .andExpect(jsonPath("$.decision").value("BLOCK"));
    }
}
