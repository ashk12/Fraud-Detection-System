package com.frauddetection.frauddetectionservice.kafka;

import com.frauddetection.frauddetectionservice.dto.FraudAlertEvent;
import com.frauddetection.frauddetectionservice.dto.TransactionEvent;
import com.frauddetection.frauddetectionservice.model.FraudRecord;
import com.frauddetection.frauddetectionservice.model.FraudScoreResult;
import com.frauddetection.frauddetectionservice.repository.FraudRecordRepository;
import com.frauddetection.frauddetectionservice.service.FraudEngineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionConsumer {

    private final FraudEngineService fraudEngineService;
    private final FraudAlertProducer fraudAlertProducer;
    private final FraudRecordRepository fraudRecordRepository;

    @KafkaListener(topics = "transactions", groupId = "fraud-detection-group")
    public void consumeTransaction(TransactionEvent event) {
        log.info("Received transaction event: {}", event.getTransactionId());

        try {
            // Run fraud detection engine
            FraudScoreResult result = fraudEngineService.evaluate(event);

            // Save fraud record to DB
            FraudRecord record = FraudRecord.builder()
                    .transactionId(event.getTransactionId())
                    .senderAccountNumber(event.getSenderAccountNumber())
                    .receiverAccountNumber(event.getReceiverAccountNumber())
                    .amount(event.getAmount())
                    .fraudScore(result.getTotalScore())
                    .decision(result.getDecision())
                    .triggeredRules(String.join(", ", result.getTriggeredRules()))
                    .build();

            fraudRecordRepository.save(record);

            // Publish fraud alert event for notification + audit services
            FraudAlertEvent alertEvent = FraudAlertEvent.builder()
                    .transactionId(event.getTransactionId())
                    .senderAccountNumber(event.getSenderAccountNumber())
                    .receiverAccountNumber(event.getReceiverAccountNumber())
                    .amount(event.getAmount())
                    .fraudScore(result.getTotalScore())
                    .decision(result.getDecision())
                    .triggeredRules(result.getTriggeredRules())
                    .timestamp(LocalDateTime.now())
                    .build();

            fraudAlertProducer.sendFraudAlert(alertEvent);

            log.info("Fraud processing complete: Transaction={} Score={} Decision={}",
                    event.getTransactionId(), result.getTotalScore(), result.getDecision());

        } catch (Exception e) {
            log.error("Error processing transaction {}: {}", event.getTransactionId(), e.getMessage());
        }
    }
}
