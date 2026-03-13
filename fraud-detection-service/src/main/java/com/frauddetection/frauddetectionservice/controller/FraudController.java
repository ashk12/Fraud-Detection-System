package com.frauddetection.frauddetectionservice.controller;

import com.frauddetection.frauddetectionservice.model.FraudRecord;
import com.frauddetection.frauddetectionservice.repository.FraudRecordRepository;
import com.frauddetection.frauddetectionservice.rules.BlacklistRule;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/fraud")
@RequiredArgsConstructor
public class FraudController {

    private final FraudRecordRepository fraudRecordRepository;
    private final BlacklistRule blacklistRule;

    @GetMapping("/records")
    public ResponseEntity<List<FraudRecord>> getAllRecords() {
        return ResponseEntity.ok(fraudRecordRepository.findAll());
    }

    @GetMapping("/records/blocked")
    public ResponseEntity<List<FraudRecord>> getBlockedTransactions() {
        return ResponseEntity.ok(fraudRecordRepository.findByDecision("BLOCKED"));
    }

    @GetMapping("/records/review")
    public ResponseEntity<List<FraudRecord>> getReviewTransactions() {
        return ResponseEntity.ok(fraudRecordRepository.findByDecision("REVIEW"));
    }

    @GetMapping("/records/{transactionId}")
    public ResponseEntity<FraudRecord> getByTransactionId(@PathVariable String transactionId) {
        return fraudRecordRepository.findByTransactionId(transactionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/records/account/{accountNumber}")
    public ResponseEntity<List<FraudRecord>> getByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(fraudRecordRepository.findBySenderAccountNumber(accountNumber));
    }

    @PostMapping("/blacklist/{accountNumber}")
    public ResponseEntity<String> addToBlacklist(@PathVariable String accountNumber) {
        blacklistRule.addToBlacklist(accountNumber);
        return ResponseEntity.ok("Account " + accountNumber + " added to blacklist");
    }

    @DeleteMapping("/blacklist/{accountNumber}")
    public ResponseEntity<String> removeFromBlacklist(@PathVariable String accountNumber) {
        blacklistRule.removeFromBlacklist(accountNumber);
        return ResponseEntity.ok("Account " + accountNumber + " removed from blacklist");
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Fraud Detection Service is running on port 8083");
    }
}
