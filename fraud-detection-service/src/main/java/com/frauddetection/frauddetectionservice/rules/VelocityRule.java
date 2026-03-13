package com.frauddetection.frauddetectionservice.rules;

import com.frauddetection.frauddetectionservice.dto.TransactionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class VelocityRule {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${fraud.velocity.max-transactions}")
    private int maxTransactions;

    @Value("${fraud.velocity.window-minutes}")
    private int windowMinutes;

    /**
     * Returns score 0-40 based on transaction velocity
     * More transactions in short window = higher score
     */
    public int evaluate(TransactionEvent event) {
        String key = "velocity:" + event.getSenderAccountNumber();

        // Increment counter
        Long count = redisTemplate.opsForValue().increment(key);

        // Set TTL only on first transaction in window
        if (count != null && count == 1) {
            redisTemplate.expire(key, windowMinutes, TimeUnit.MINUTES);
        }

        log.info("Velocity check for {}: {} transactions in {} mins",
                event.getSenderAccountNumber(), count, windowMinutes);

        if (count != null && count > maxTransactions) {
            log.warn("HIGH VELOCITY: Account {} made {} transactions in {} minutes",
                    event.getSenderAccountNumber(), count, windowMinutes);
            return 40; // High risk score
        }

        return 0;
    }

    public String getRuleName() {
        return "VELOCITY_CHECK";
    }
}
