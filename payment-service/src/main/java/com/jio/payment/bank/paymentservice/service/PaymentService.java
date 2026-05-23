package com.jio.payment.bank.paymentservice.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.jio.payment.bank.paymentservice.dto.PaymentRequest;
import com.jio.payment.bank.paymentservice.dto.PaymentResponse;
import com.jio.payment.bank.paymentservice.entity.IdempotencyRecord;
import com.jio.payment.bank.paymentservice.entity.Payment;
import com.jio.payment.bank.paymentservice.enums.PaymentStatus;
import com.jio.payment.bank.paymentservice.repository.IdempotencyRepository;
import com.jio.payment.bank.paymentservice.repository.PaymentRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    private final IdempotencyRepository idempotencyRepository;

    @Transactional
    public PaymentResponse initiatePayment(
            PaymentRequest request,
            String idempotencyKey
    ) {

        // CHECK DUPLICATE REQUEST

        IdempotencyRecord existing =
                idempotencyRepository.findByIdempotencyKey(idempotencyKey)
                        .orElse(null);

        if (existing != null) {

            return PaymentResponse.builder()
                    .status("DUPLICATE_REQUEST")
                    .paymentReference(existing.getResponseBody())
                    .build();
        }

        // CREATE PAYMENT

        Payment payment = Payment.builder()
                .paymentReference(UUID.randomUUID().toString())
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .status(PaymentStatus.SUCCESS)
                .createdAt(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // SAVE IDEMPOTENCY

        IdempotencyRecord record = IdempotencyRecord.builder()
                .idempotencyKey(idempotencyKey)
                .responseBody(savedPayment.getPaymentReference())
                .createdAt(LocalDateTime.now())
                .build();

        idempotencyRepository.save(record);

        return PaymentResponse.builder()
                .paymentId(savedPayment.getId())
                .paymentReference(savedPayment.getPaymentReference())
                .status(savedPayment.getStatus().name())
                .build();
    }

    public Payment getPayment(Long paymentId) {

        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
}