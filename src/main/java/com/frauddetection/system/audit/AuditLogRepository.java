package com.frauddetection.system.audit;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop20ByOrderByCreatedAtDesc();

    Optional<AuditLog> findByTransactionId(String transactionId);

    long countByDecision(String decision);
}
