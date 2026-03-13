package com.frauddetection.frauddetectionservice.kafka;

import com.frauddetection.frauddetectionservice.dto.FraudAlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudAlertProducer {

    private static final String TOPIC = "fraud-alerts";
    private final KafkaTemplate<String, FraudAlertEvent> kafkaTemplate;

    public void sendFraudAlert(FraudAlertEvent alertEvent) {
        log.info("Publishing fraud alert for transaction: {} | Decision: {}",
                alertEvent.getTransactionId(), alertEvent.getDecision());
        kafkaTemplate.send(TOPIC, alertEvent.getTransactionId(), alertEvent);
    }
}
