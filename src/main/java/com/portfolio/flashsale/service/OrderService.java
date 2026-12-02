package com.portfolio.flashsale.service;

import com.portfolio.flashsale.domain.Order;
import com.portfolio.flashsale.domain.ProductDrop;
import com.portfolio.flashsale.exception.ResourceNotFoundException;
import com.portfolio.flashsale.repository.OrderRepository;
import com.portfolio.flashsale.repository.ProductDropRepository;
import com.portfolio.flashsale.web.CreateOrderRequest;
import com.portfolio.flashsale.web.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final ProductDropRepository dropRepository;
    private final OrderRepository orderRepository;

    public OrderService(ProductDropRepository dropRepository, OrderRepository orderRepository) {
        this.dropRepository = dropRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse placeOrder(String idempotencyKey, CreateOrderRequest request) {
        // 1. Return existing order if this request is a retry
        var existing = orderRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return OrderResponse.from(existing.get());
        }

        // 2. Lock the product row for the duration of this transaction
        ProductDrop drop = dropRepository.findByIdForUpdate(request.dropId())
                .orElseThrow(() -> new ResourceNotFoundException("Drop not found: " + request.dropId()));

        // 3. Decrement stock safely (throws OutOfStockException if insufficient)
        drop.reserveStock(request.quantity());

        // 4. Persist order
        long totalCents = drop.getPriceCents() * request.quantity();
        Order order = new Order(
                drop.getId(),
                request.customerEmail(),
                request.quantity(),
                totalCents,
                idempotencyKey
        );
        Order saved = orderRepository.save(order);
        return OrderResponse.from(saved);
    }
}
