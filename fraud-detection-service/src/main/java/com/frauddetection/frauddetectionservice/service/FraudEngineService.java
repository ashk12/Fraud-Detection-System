package com.frauddetection.frauddetectionservice.service;

import com.frauddetection.frauddetectionservice.dto.TransactionEvent;
import com.frauddetection.frauddetectionservice.model.FraudScoreResult;
import com.frauddetection.frauddetectionservice.rules.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudEngineService {

    private final VelocityRule velocityRule;
    private final HighAmountRule highAmountRule;
    private final BlacklistRule blacklistRule;
    private final OffHoursRule offHoursRule;

    @Value("${fraud.score.block-threshold}")
    private int blockThreshold;

    @Value("${fraud.score.review-threshold}")
    private int reviewThreshold;

    /**
     * Core fraud detection logic
     * Evaluates all rules and returns combined fraud score + decision
     */
    public FraudScoreResult evaluate(TransactionEvent event) {
        log.info("Starting fraud evaluation for transaction: {}", event.getTransactionId());

        List<String> triggeredRules = new ArrayList<>();
        int totalScore = 0;

        // Rule 1: Velocity Check (max score: 40)
        int velocityScore = velocityRule.evaluate(event);
        if (velocityScore > 0) triggeredRules.add(velocityRule.getRuleName());
        totalScore += velocityScore;

        // Rule 2: High Amount Check (max score: 30)
        int amountScore = highAmountRule.evaluate(event);
        if (amountScore > 0) triggeredRules.add(highAmountRule.getRuleName());
        totalScore += amountScore;

        // Rule 3: Blacklist Check (max score: 100 - instant block)
        int blacklistScore = blacklistRule.evaluate(event);
        if (blacklistScore > 0) triggeredRules.add(blacklistRule.getRuleName());
        totalScore += blacklistScore;

        // Rule 4: Off Hours Check (max score: 20)
        int offHoursScore = offHoursRule.evaluate(event);
        if (offHoursScore > 0) triggeredRules.add(offHoursRule.getRuleName());
        totalScore += offHoursScore;

        // Cap score at 100
        totalScore = Math.min(totalScore, 100);

        String decision = FraudScoreResult.getDecision(totalScore, blockThreshold, reviewThreshold);

        log.info("Fraud evaluation complete for {}: Score={}, Decision={}, Rules={}",
                event.getTransactionId(), totalScore, decision, triggeredRules);

        return FraudScoreResult.builder()
                .totalScore(totalScore)
                .decision(decision)
                .triggeredRules(triggeredRules)
                .build();
    }
}
