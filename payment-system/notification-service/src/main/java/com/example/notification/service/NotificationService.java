package com.example.notification.service;

import com.example.notification.dto.PaymentEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 2000, multiplier = 2.0),
            autoCreateTopics = "false",
            dltStrategy = DltStrategy.FAIL_ON_ERROR
    )
    @KafkaListener(topics = "payment-events", groupId = "notification-group")
    public void consumePaymentEvent(PaymentEvent event) {
        log.info("Received Payment Event for Order: {} with status: {}", event.getOrderId(), event.getStatus());
        
        // Simulate processing failure to trigger retry and DLT
        if (event.getOrderId() != null && event.getOrderId().startsWith("FAIL")) {
            throw new RuntimeException("Simulated failure to process notification for order: " + event.getOrderId());
        }

        log.info("Notification sent successfully for payment ID: {}", event.getPaymentId());
    }

    @KafkaListener(topics = "payment-events-dlt", groupId = "notification-dlt-group")
    public void consumeDeadLetterTopic(PaymentEvent event) {
        log.error("Received message in DLT. Failed to process notification for Order: {}, Payment: {}", event.getOrderId(), event.getPaymentId());
        // Handle failed message (e.g., save to database, alert admin)
    }
}
