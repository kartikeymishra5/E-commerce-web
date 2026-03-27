package com.example.demo.dto.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.entity.OrderStatus;

public record OrderResponse(
        Long orderId,
        Long userId,
        BigDecimal totalAmount,
        OrderStatus status,
        LocalDateTime orderDate,
        List<OrderItemResponse> items) {
}
