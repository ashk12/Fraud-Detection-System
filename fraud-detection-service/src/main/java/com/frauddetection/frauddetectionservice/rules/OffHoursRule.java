package com.frauddetection.frauddetectionservice.rules;

import com.frauddetection.frauddetectionservice.dto.TransactionEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.time.LocalTime;

@Component
@Slf4j
public class OffHoursRule {

    // Suspicious hours: 12 AM - 5 AM
    private static final LocalTime SUSPICIOUS_START = LocalTime.of(0, 0);
    private static final LocalTime SUSPICIOUS_END = LocalTime.of(5, 0);

    /**
     * Returns score 0-20 based on transaction time
     */
    public int evaluate(TransactionEvent event) {
        if (event.getTimestamp() == null) return 0;

        LocalTime transactionTime = event.getTimestamp().toLocalTime();

        boolean isOffHours = transactionTime.isAfter(SUSPICIOUS_START)
                && transactionTime.isBefore(SUSPICIOUS_END);

        if (isOffHours) {
            log.warn("OFF HOURS: Transaction {} at suspicious time {}",
                    event.getTransactionId(), transactionTime);
            return 20;
        }

        return 0;
    }

    public String getRuleName() {
        return "OFF_HOURS_CHECK";
    }
}
