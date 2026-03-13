package com.frauddetection.auditservice.kafka;

import com.frauddetection.auditservice.dto.FraudAlertEvent;
import com.frauddetection.auditservice.model.AuditLog;
import com.frauddetection.auditservice.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditConsumer {

    private final AuditLogRepository auditLogRepository;

    @KafkaListener(topics = "fraud-alerts", groupId = "audit-group")
    public void consumeFraudAlert(FraudAlertEvent event) {
        log.info("Audit Service recording: {} | Decision: {}",
                event.getTransactionId(), event.getDecision());

        AuditLog log2 = AuditLog.builder()
                .transactionId(event.getTransactionId())
                .senderAccountNumber(event.getSenderAccountNumber())
                .receiverAccountNumber(event.getReceiverAccountNumber())
                .amount(event.getAmount())
                .fraudScore(event.getFraudScore())
                .decision(event.getDecision())
                .triggeredRules(event.getTriggeredRules() != null
                        ? String.join(", ", event.getTriggeredRules()) : "")
                .transactionTime(event.getTimestamp())
                .build();

        auditLogRepository.save(log2);
        log.info("Audit log saved for transaction: {}", event.getTransactionId());
    }
}
