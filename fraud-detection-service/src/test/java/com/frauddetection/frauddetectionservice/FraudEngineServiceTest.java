package com.frauddetection.frauddetectionservice;

import com.frauddetection.frauddetectionservice.dto.TransactionEvent;
import com.frauddetection.frauddetectionservice.model.FraudScoreResult;
import com.frauddetection.frauddetectionservice.rules.BlacklistRule;
import com.frauddetection.frauddetectionservice.rules.HighAmountRule;
import com.frauddetection.frauddetectionservice.rules.OffHoursRule;
import com.frauddetection.frauddetectionservice.rules.VelocityRule;
import com.frauddetection.frauddetectionservice.service.FraudEngineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FraudEngineServiceTest {

    @Mock private VelocityRule velocityRule;
    @Mock private HighAmountRule highAmountRule;
    @Mock private BlacklistRule blacklistRule;
    @Mock private OffHoursRule offHoursRule;

    @InjectMocks
    private FraudEngineService fraudEngineService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(fraudEngineService, "blockThreshold", 80);
        ReflectionTestUtils.setField(fraudEngineService, "reviewThreshold", 50);
    }

    private TransactionEvent buildEvent(double amount) {
        return TransactionEvent.builder()
                .transactionId("TXN-001")
                .senderAccountNumber("ACC123")
                .receiverAccountNumber("ACC456")
                .amount(amount)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Test
    void testCleanTransaction_ShouldBeApproved() {
        when(velocityRule.evaluate(any())).thenReturn(0);
        when(highAmountRule.evaluate(any())).thenReturn(0);
        when(blacklistRule.evaluate(any())).thenReturn(0);
        when(offHoursRule.evaluate(any())).thenReturn(0);
        when(velocityRule.getRuleName()).thenReturn("VELOCITY_CHECK");
        when(highAmountRule.getRuleName()).thenReturn("HIGH_AMOUNT_CHECK");
        when(blacklistRule.getRuleName()).thenReturn("BLACKLIST_CHECK");
        when(offHoursRule.getRuleName()).thenReturn("OFF_HOURS_CHECK");

        FraudScoreResult result = fraudEngineService.evaluate(buildEvent(1000.0));

        assertEquals("APPROVED", result.getDecision());
        assertEquals(0, result.getTotalScore());
        assertTrue(result.getTriggeredRules().isEmpty());
    }

    @Test
    void testHighAmountTransaction_ShouldBeReview() {
        when(velocityRule.evaluate(any())).thenReturn(0);
        when(highAmountRule.evaluate(any())).thenReturn(30);
        when(blacklistRule.evaluate(any())).thenReturn(0);
        when(offHoursRule.evaluate(any())).thenReturn(20);
        when(velocityRule.getRuleName()).thenReturn("VELOCITY_CHECK");
        when(highAmountRule.getRuleName()).thenReturn("HIGH_AMOUNT_CHECK");
        when(blacklistRule.getRuleName()).thenReturn("BLACKLIST_CHECK");
        when(offHoursRule.getRuleName()).thenReturn("OFF_HOURS_CHECK");

        FraudScoreResult result = fraudEngineService.evaluate(buildEvent(55000.0));

        assertEquals("REVIEW", result.getDecision());
        assertEquals(50, result.getTotalScore());
        assertTrue(result.getTriggeredRules().contains("HIGH_AMOUNT_CHECK"));
        assertTrue(result.getTriggeredRules().contains("OFF_HOURS_CHECK"));
    }

    @Test
    void testBlacklistedAccount_ShouldBeBlocked() {
        when(velocityRule.evaluate(any())).thenReturn(0);
        when(highAmountRule.evaluate(any())).thenReturn(0);
        when(blacklistRule.evaluate(any())).thenReturn(100);
        when(offHoursRule.evaluate(any())).thenReturn(0);
        when(velocityRule.getRuleName()).thenReturn("VELOCITY_CHECK");
        when(highAmountRule.getRuleName()).thenReturn("HIGH_AMOUNT_CHECK");
        when(blacklistRule.getRuleName()).thenReturn("BLACKLIST_CHECK");
        when(offHoursRule.getRuleName()).thenReturn("OFF_HOURS_CHECK");

        FraudScoreResult result = fraudEngineService.evaluate(buildEvent(500.0));

        assertEquals("BLOCKED", result.getDecision());
        assertEquals(100, result.getTotalScore());
        assertTrue(result.getTriggeredRules().contains("BLACKLIST_CHECK"));
    }

    @Test
    void testHighVelocityAndHighAmount_ShouldBeBlocked() {
        when(velocityRule.evaluate(any())).thenReturn(40);
        when(highAmountRule.evaluate(any())).thenReturn(30);
        when(blacklistRule.evaluate(any())).thenReturn(0);
        when(offHoursRule.evaluate(any())).thenReturn(20);
        when(velocityRule.getRuleName()).thenReturn("VELOCITY_CHECK");
        when(highAmountRule.getRuleName()).thenReturn("HIGH_AMOUNT_CHECK");
        when(blacklistRule.getRuleName()).thenReturn("BLACKLIST_CHECK");
        when(offHoursRule.getRuleName()).thenReturn("OFF_HOURS_CHECK");

        FraudScoreResult result = fraudEngineService.evaluate(buildEvent(60000.0));

        assertEquals("BLOCKED", result.getDecision());
        assertEquals(90, result.getTotalScore());
        assertEquals(3, result.getTriggeredRules().size());
    }

    @Test
    void testScoreDecision_BlockThreshold() {
        assertEquals("BLOCKED", FraudScoreResult.getDecision(80, 80, 50));
        assertEquals("BLOCKED", FraudScoreResult.getDecision(95, 80, 50));
    }

    @Test
    void testScoreDecision_ReviewThreshold() {
        assertEquals("REVIEW", FraudScoreResult.getDecision(50, 80, 50));
        assertEquals("REVIEW", FraudScoreResult.getDecision(79, 80, 50));
    }

    @Test
    void testScoreDecision_Approved() {
        assertEquals("APPROVED", FraudScoreResult.getDecision(0, 80, 50));
        assertEquals("APPROVED", FraudScoreResult.getDecision(49, 80, 50));
    }
}
