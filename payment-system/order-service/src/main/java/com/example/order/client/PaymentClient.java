package com.example.order.client;

import com.example.order.dto.PaymentRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service", url = "http://localhost:8082")
public interface PaymentClient {
    
    @PostMapping("/payments")
    Object initiatePayment(@RequestBody PaymentRequest request);

    @GetMapping("/payments/status/{idempotencyKey}")
    Object getPaymentStatus(@PathVariable("idempotencyKey") String idempotencyKey);
}
