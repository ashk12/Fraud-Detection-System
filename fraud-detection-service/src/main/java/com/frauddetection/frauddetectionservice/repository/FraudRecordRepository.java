package com.frauddetection.frauddetectionservice.repository;

import com.frauddetection.frauddetectionservice.model.FraudRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FraudRecordRepository extends JpaRepository<FraudRecord, Long> {
    Optional<FraudRecord> findByTransactionId(String transactionId);
    List<FraudRecord> findByDecision(String decision);
    List<FraudRecord> findBySenderAccountNumber(String accountNumber);
}
