package com.example.order.service;

import com.example.order.client.PaymentClient;
import com.example.order.dto.PaymentRequest;
import com.example.order.model.Order;
import com.example.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentClient paymentClient;

    @Transactional
    public Order createOrder(Order order) {
        order.setStatus("CREATED");
        order = orderRepository.save(order);

        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setIdempotencyKey(UUID.randomUUID().toString());
        paymentRequest.setOrderId(order.getId().toString());
        paymentRequest.setAmount(order.getTotalAmount());

        try {
            // Synchronous call to payment service
            Object paymentResponse = paymentClient.initiatePayment(paymentRequest);
            order.setStatus("PAYMENT_INITIATED");
            // Extract payment ID from response in a real scenario
        } catch (Exception e) {
            order.setStatus("FAILED");
        }

        return orderRepository.save(order);
    }
}
