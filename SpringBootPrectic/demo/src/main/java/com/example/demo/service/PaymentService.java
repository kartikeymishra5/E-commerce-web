package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import com.example.demo.dto.payment.PaymentRequest;
import com.example.demo.dto.payment.PaymentResponse;
import com.example.demo.entity.AppUser;
import com.example.demo.entity.Order;
import com.example.demo.entity.Payment;
import com.example.demo.entity.PaymentStatus;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final CartService cartService;

    @Transactional
    public PaymentResponse processPayment(String email, Long orderId, PaymentRequest request) {
        Order order = orderService.findOrder(orderId);
        AppUser user = cartService.findUser(email);
        if (!order.getUser().getId().equals(user.getId()) && user.getRole() != com.example.demo.entity.Role.ADMIN) {
            throw new AccessDeniedException("You are not allowed to pay for this order");
        }

        boolean success = request != null && request.forceSuccess() != null
                ? request.forceSuccess()
                : ThreadLocalRandom.current().nextBoolean();

        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElseGet(Payment::new);

        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaidAt(LocalDateTime.now());
        payment.setStatus(success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);
        payment.setTransactionReference("PAY-" + UUID.randomUUID());

        return toResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(String email, Long orderId) {
        Order order = orderService.findOrder(orderId);
        AppUser user = cartService.findUser(email);
        if (!order.getUser().getId().equals(user.getId()) && user.getRole() != com.example.demo.entity.Role.ADMIN) {
            throw new AccessDeniedException("You are not allowed to view this payment");
        }

        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order id: " + orderId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getTransactionReference(),
                payment.getPaidAt());
    }
}
