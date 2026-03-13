package com.frauddetection.frauddetectionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEvent {
    private String transactionId;
    private String senderAccountNumber;
    private String receiverAccountNumber;
    private Double amount;
    private String description;
    private LocalDateTime timestamp;
}
