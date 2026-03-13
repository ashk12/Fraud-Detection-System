package com.frauddetection.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlertEvent {
    private String transactionId;
    private String senderAccountNumber;
    private String receiverAccountNumber;
    private Double amount;
    private int fraudScore;
    private String decision;
    private List<String> triggeredRules;
    private LocalDateTime timestamp;
}
