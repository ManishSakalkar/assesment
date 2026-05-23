package com.jio.payment.bank.paymentservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jio.payment.bank.paymentservice.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}