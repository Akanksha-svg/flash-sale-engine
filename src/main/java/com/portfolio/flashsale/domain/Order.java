package com.portfolio.flashsale.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    private UUID id;

    @Column(name = "drop_id", nullable = false)
    private UUID dropId;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "total_cents", nullable = false)
    private long totalCents;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Order() {}

    public Order(UUID dropId, String customerEmail, int quantity, long totalCents, String idempotencyKey) {
        this.id = UUID.randomUUID();
        this.dropId = dropId;
        this.customerEmail = customerEmail;
        this.quantity = quantity;
        this.totalCents = totalCents;
        this.status = OrderStatus.CONFIRMED;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getDropId() { return dropId; }
    public String getCustomerEmail() { return customerEmail; }
    public int getQuantity() { return quantity; }
    public long getTotalCents() { return totalCents; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
