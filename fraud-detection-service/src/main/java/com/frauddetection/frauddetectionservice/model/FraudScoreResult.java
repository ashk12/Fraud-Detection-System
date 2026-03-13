package com.frauddetection.frauddetectionservice.model;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class FraudScoreResult {
    private int totalScore;
    private String decision;           // APPROVED, REVIEW, BLOCKED
    private List<String> triggeredRules;

    public static String getDecision(int score, int blockThreshold, int reviewThreshold) {
        if (score >= blockThreshold) return "BLOCKED";
        if (score >= reviewThreshold) return "REVIEW";
        return "APPROVED";
    }
}
