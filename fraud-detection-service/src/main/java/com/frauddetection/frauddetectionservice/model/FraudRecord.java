package com.frauddetection.frauddetectionservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transactionId;
    private String senderAccountNumber;
    private String receiverAccountNumber;
    private Double amount;
    private int fraudScore;
    private String decision;

    @Column(length = 1000)
    private String triggeredRules;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
