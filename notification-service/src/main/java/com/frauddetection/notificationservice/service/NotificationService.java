package com.frauddetection.notificationservice.service;

import com.frauddetection.notificationservice.dto.FraudAlertEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    public void processAlert(FraudAlertEvent event) {
        switch (event.getDecision()) {
            case "BLOCKED" -> sendBlockedAlert(event);
            case "REVIEW"  -> sendReviewAlert(event);
            case "APPROVED"-> sendApprovedNotification(event);
            default        -> log.warn("Unknown decision: {}", event.getDecision());
        }
    }

    private void sendBlockedAlert(FraudAlertEvent event) {
        log.error("🚨 FRAUD ALERT - TRANSACTION BLOCKED");
        log.error("   Transaction ID : {}", event.getTransactionId());
        log.error("   Sender         : {}", event.getSenderAccountNumber());
        log.error("   Receiver       : {}", event.getReceiverAccountNumber());
        log.error("   Amount         : ₹{}", event.getAmount());
        log.error("   Fraud Score    : {}/100", event.getFraudScore());
        log.error("   Triggered Rules: {}", event.getTriggeredRules());
        log.error("   Action         : Transaction BLOCKED. User notified via SMS/Email.");
        // In production: integrate with SMS (Twilio) or Email (SendGrid) here
    }

    private void sendReviewAlert(FraudAlertEvent event) {
        log.warn("⚠️  FRAUD WARNING - TRANSACTION FLAGGED FOR REVIEW");
        log.warn("   Transaction ID : {}", event.getTransactionId());
        log.warn("   Sender         : {}", event.getSenderAccountNumber());
        log.warn("   Amount         : ₹{}", event.getAmount());
        log.warn("   Fraud Score    : {}/100", event.getFraudScore());
        log.warn("   Triggered Rules: {}", event.getTriggeredRules());
        log.warn("   Action         : Transaction queued for manual review.");
    }

    private void sendApprovedNotification(FraudAlertEvent event) {
        log.info("✅ TRANSACTION APPROVED");
        log.info("   Transaction ID : {}", event.getTransactionId());
        log.info("   Sender         : {}", event.getSenderAccountNumber());
        log.info("   Amount         : ₹{}", event.getAmount());
        log.info("   Fraud Score    : {}/100", event.getFraudScore());
    }
}
