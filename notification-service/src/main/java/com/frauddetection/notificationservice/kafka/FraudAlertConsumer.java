package com.frauddetection.notificationservice.kafka;

import com.frauddetection.notificationservice.dto.FraudAlertEvent;
import com.frauddetection.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudAlertConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "fraud-alerts", groupId = "notification-group")
    public void consumeFraudAlert(FraudAlertEvent event) {
        log.info("Notification Service received fraud alert: {} | Decision: {}",
                event.getTransactionId(), event.getDecision());
        notificationService.processAlert(event);
    }
}
