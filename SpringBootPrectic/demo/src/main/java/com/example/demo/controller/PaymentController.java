package com.example.demo.controller;

import com.example.demo.dto.payment.PaymentRequest;
import com.example.demo.dto.payment.PaymentResponse;
import com.example.demo.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Simulated payment processing")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/{orderId}")
    @Operation(summary = "Simulate payment for an order")
    public ResponseEntity<PaymentResponse> processPayment(
            Authentication authentication,
            @PathVariable Long orderId,
            @RequestBody(required = false) PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.processPayment(authentication.getName(), orderId, request));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Fetch payment details for an order")
    public ResponseEntity<PaymentResponse> getPayment(Authentication authentication, @PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPayment(authentication.getName(), orderId));
    }
}
