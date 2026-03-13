package com.frauddetection.frauddetectionservice.rules;

import com.frauddetection.frauddetectionservice.dto.TransactionEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class HighAmountRule {

    @Value("${fraud.amount.high-value-threshold}")
    private double highValueThreshold;

    /**
     * Returns score 0-30 based on transaction amount
     */
    public int evaluate(TransactionEvent event) {
        if (event.getAmount() >= highValueThreshold) {
            log.warn("HIGH AMOUNT: Transaction {} is ₹{} which exceeds threshold ₹{}",
                    event.getTransactionId(), event.getAmount(), highValueThreshold);
            return 30;
        }

        // Partial score for moderately high amounts (50% of threshold)
        if (event.getAmount() >= highValueThreshold * 0.5) {
            log.info("MODERATE AMOUNT: Transaction {} is ₹{}",
                    event.getTransactionId(), event.getAmount());
            return 15;
        }

        return 0;
    }

    public String getRuleName() {
        return "HIGH_AMOUNT_CHECK";
    }
}
