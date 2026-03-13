package com.frauddetection.transactionservice.kafka;

import com.frauddetection.transactionservice.dto.TransactionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionProducer {

    private static final String TOPIC = "transactions";
    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    public void sendTransactionEvent(TransactionEvent event) {
        log.info("Publishing transaction event to Kafka: {}", event.getTransactionId());
        kafkaTemplate.send(TOPIC, event.getTransactionId(), event);
        log.info("Transaction event published successfully: {}", event.getTransactionId());
    }
}
