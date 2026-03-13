package com.frauddetection.frauddetectionservice.rules;

import com.frauddetection.frauddetectionservice.dto.TransactionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BlacklistRule {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String BLACKLIST_KEY = "blacklist:accounts";

    /**
     * Returns score 0-100 based on blacklist status
     * Blacklisted account = instant maximum score
     */
    public int evaluate(TransactionEvent event) {
        // Check sender
        Boolean senderBlacklisted = redisTemplate.opsForSet()
                .isMember(BLACKLIST_KEY, event.getSenderAccountNumber());

        if (Boolean.TRUE.equals(senderBlacklisted)) {
            log.warn("BLACKLISTED SENDER: Account {} is blacklisted", event.getSenderAccountNumber());
            return 100;
        }

        // Check receiver
        Boolean receiverBlacklisted = redisTemplate.opsForSet()
                .isMember(BLACKLIST_KEY, event.getReceiverAccountNumber());

        if (Boolean.TRUE.equals(receiverBlacklisted)) {
            log.warn("BLACKLISTED RECEIVER: Account {} is blacklisted", event.getReceiverAccountNumber());
            return 60;
        }

        return 0;
    }

    public void addToBlacklist(String accountNumber) {
        redisTemplate.opsForSet().add(BLACKLIST_KEY, accountNumber);
        log.info("Account {} added to blacklist", accountNumber);
    }

    public void removeFromBlacklist(String accountNumber) {
        redisTemplate.opsForSet().remove(BLACKLIST_KEY, accountNumber);
        log.info("Account {} removed from blacklist", accountNumber);
    }

    public String getRuleName() {
        return "BLACKLIST_CHECK";
    }
}
