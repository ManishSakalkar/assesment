package com.example.payment.service;

import com.example.payment.dto.PaymentRequest;
import com.example.payment.model.Payment;
import com.example.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testInitiatePayment_Idempotent() {
        PaymentRequest request = new PaymentRequest();
        request.setIdempotencyKey("test-key-123");
        request.setOrderId("order-1");
        request.setAmount(new BigDecimal("100.00"));

        Payment existingPayment = new Payment();
        existingPayment.setIdempotencyKey("test-key-123");
        existingPayment.setStatus("COMPLETED");

        when(paymentRepository.findByIdempotencyKey("test-key-123")).thenReturn(Optional.of(existingPayment));

        Payment result = paymentService.initiatePayment(request);

        assertEquals("COMPLETED", result.getStatus());
        verify(paymentRepository, times(1)).findByIdempotencyKey("test-key-123");
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testInitiatePayment_NewPayment() {
        PaymentRequest request = new PaymentRequest();
        request.setIdempotencyKey("test-key-new");
        request.setOrderId("order-2");
        request.setAmount(new BigDecimal("200.00"));

        when(paymentRepository.findByIdempotencyKey("test-key-new")).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> {
            Payment p = i.getArgument(0);
            p.setId(1L);
            return p;
        });

        Payment result = paymentService.initiatePayment(request);

        assertNotNull(result);
        assertEquals("test-key-new", result.getIdempotencyKey());
        verify(paymentRepository, times(2)).save(any(Payment.class));
        verify(kafkaTemplate, times(1)).send(eq("payment-events"), any());
    }
}
