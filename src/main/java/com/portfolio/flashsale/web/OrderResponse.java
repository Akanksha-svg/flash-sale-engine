package com.portfolio.flashsale.web;

import com.portfolio.flashsale.domain.Order;
import com.portfolio.flashsale.domain.OrderStatus;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        UUID dropId,
        String customerEmail,
        int quantity,
        long totalCents,
        OrderStatus status,
        Instant createdAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getDropId(),
                order.getCustomerEmail(),
                order.getQuantity(),
                order.getTotalCents(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
