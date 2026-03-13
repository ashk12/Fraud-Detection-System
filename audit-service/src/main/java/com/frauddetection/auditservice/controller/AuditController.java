package com.frauddetection.auditservice.controller;

import com.frauddetection.auditservice.model.AuditLog;
import com.frauddetection.auditservice.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping("/logs")
    public ResponseEntity<List<AuditLog>> getAllLogs() {
        return ResponseEntity.ok(auditLogRepository.findAll());
    }

    @GetMapping("/logs/blocked")
    public ResponseEntity<List<AuditLog>> getBlockedLogs() {
        return ResponseEntity.ok(auditLogRepository.findByDecision("BLOCKED"));
    }

    @GetMapping("/logs/review")
    public ResponseEntity<List<AuditLog>> getReviewLogs() {
        return ResponseEntity.ok(auditLogRepository.findByDecision("REVIEW"));
    }

    @GetMapping("/logs/approved")
    public ResponseEntity<List<AuditLog>> getApprovedLogs() {
        return ResponseEntity.ok(auditLogRepository.findByDecision("APPROVED"));
    }

    @GetMapping("/logs/account/{accountNumber}")
    public ResponseEntity<List<AuditLog>> getByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(auditLogRepository.findBySenderAccountNumber(accountNumber));
    }

    @GetMapping("/logs/transaction/{transactionId}")
    public ResponseEntity<List<AuditLog>> getByTransaction(@PathVariable String transactionId) {
        return ResponseEntity.ok(auditLogRepository.findByTransactionId(transactionId));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Audit Service is running on port 8085");
    }
}
