package com.frauddetection.transactionservice.repository;

import com.frauddetection.transactionservice.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findBySenderAccountNumber(String accountNumber);
    List<Transaction> findBySenderAccountNumberAndCreatedAtAfter(String accountNumber, LocalDateTime after);
}
