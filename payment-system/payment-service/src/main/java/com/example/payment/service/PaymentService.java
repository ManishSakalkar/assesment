package com.example.payment.service;

import com.example.payment.dto.PaymentEvent;
import com.example.payment.dto.PaymentRequest;
import com.example.payment.model.Payment;
import com.example.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public Payment initiatePayment(PaymentRequest request) {
        // Idempotency check
        Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());
        if (existingPayment.isPresent()) {
            return existingPayment.get();
        }

        Payment payment = new Payment();
        payment.setIdempotencyKey(request.getIdempotencyKey());
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");

        payment = paymentRepository.save(payment);

        // Simulate payment processing
        boolean success = Math.random() > 0.2; // 80% success rate
        
        if (success) {
            payment.setStatus("COMPLETED");
        } else {
            payment.setStatus("FAILED");
        }
        
        payment = paymentRepository.save(payment);

        // Publish event to Kafka
        PaymentEvent event = new PaymentEvent(
                payment.getOrderId(), 
                payment.getId().toString(), 
                payment.getStatus(),
                "Payment processed"
        );
        kafkaTemplate.send("payment-events", event);

        return payment;
    }

    public Payment getPaymentStatus(String idempotencyKey) {
        return paymentRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new RuntimeException("Payment not found for key: " + idempotencyKey));
    }
}
