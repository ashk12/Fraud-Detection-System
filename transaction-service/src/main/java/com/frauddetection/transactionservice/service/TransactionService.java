package com.frauddetection.transactionservice.service;

import com.frauddetection.transactionservice.dto.TransactionEvent;
import com.frauddetection.transactionservice.dto.TransactionRequest;
import com.frauddetection.transactionservice.kafka.TransactionProducer;
import com.frauddetection.transactionservice.model.Transaction;
import com.frauddetection.transactionservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionProducer transactionProducer;

    public Transaction initiateTransaction(TransactionRequest request) {
        // Save transaction as PENDING
        Transaction transaction = Transaction.builder()
                .transactionId(UUID.randomUUID().toString())
                .senderAccountNumber(request.getSenderAccountNumber())
                .receiverAccountNumber(request.getReceiverAccountNumber())
                .amount(request.getAmount())
                .description(request.getDescription())
                .status(Transaction.TransactionStatus.PENDING)
                .build();

        transactionRepository.save(transaction);
        log.info("Transaction saved with ID: {}", transaction.getTransactionId());

        // Publish to Kafka for fraud detection
        TransactionEvent event = TransactionEvent.builder()
                .transactionId(transaction.getTransactionId())
                .senderAccountNumber(transaction.getSenderAccountNumber())
                .receiverAccountNumber(transaction.getReceiverAccountNumber())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .timestamp(LocalDateTime.now())
                .build();

        transactionProducer.sendTransactionEvent(event);

        return transaction;
    }

    public List<Transaction> getTransactionHistory(String accountNumber) {
        return transactionRepository.findBySenderAccountNumber(accountNumber);
    }

    public Transaction getTransactionById(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionId));
    }

    public void updateTransactionStatus(String transactionId, Transaction.TransactionStatus status) {
        Transaction transaction = getTransactionById(transactionId);
        transaction.setStatus(status);
        transactionRepository.save(transaction);
        log.info("Transaction {} status updated to {}", transactionId, status);
    }
}
