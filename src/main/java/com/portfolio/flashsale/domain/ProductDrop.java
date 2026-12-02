package com.portfolio.flashsale.domain;

import com.portfolio.flashsale.exception.OutOfStockException;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "product_drops")
public class ProductDrop {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String name;

    @Column(name = "price_cents", nullable = false)
    private long priceCents;

    @Column(name = "available_stock", nullable = false)
    private int availableStock;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ProductDrop() {}

    public ProductDrop(UUID id, String sku, String name, long priceCents, int availableStock) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.priceCents = priceCents;
        this.availableStock = availableStock;
        this.createdAt = Instant.now();
    }

    public void reserveStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (this.availableStock < quantity) {
            throw new OutOfStockException("Insufficient stock for SKU: " + this.sku);
        }
        this.availableStock -= quantity;
    }

    public UUID getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public long getPriceCents() { return priceCents; }
    public int getAvailableStock() { return availableStock; }
}
