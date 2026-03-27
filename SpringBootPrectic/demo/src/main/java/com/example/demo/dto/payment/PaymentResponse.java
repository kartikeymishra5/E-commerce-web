package com.example.demo.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.PaymentStatus;

public record PaymentResponse(
        Long paymentId,
        Long orderId,
        BigDecimal amount,
        PaymentStatus status,
        String transactionReference,
        LocalDateTime paidAt) {
}
