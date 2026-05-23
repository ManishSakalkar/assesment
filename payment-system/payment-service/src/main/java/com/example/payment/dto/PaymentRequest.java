package com.example.payment.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequest {
    private String idempotencyKey;
    private String orderId;
    private BigDecimal amount;
}
