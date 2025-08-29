package org.stockexchange.model;

import org.stockexchange.enums.OrderStatus;
import org.stockexchange.enums.OrderType;

import java.time.LocalDateTime;
import java.util.UUID;

public class Order {
    private final UUID id;
    private final UUID userId;
    private final UUID stockId;
    private final OrderType type;
    private int quantity;
    private final int originalQuantity;
    private final double price;
    private final LocalDateTime createdAt;
    private OrderStatus status;

    public Order(UUID userId, UUID stockId, OrderType type, int quantity, double price) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.stockId = stockId;
        this.type = type;
        this.quantity = quantity;
        this.originalQuantity = quantity;
        this.price = price;
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getStockId() {
        return stockId;
    }

    public OrderType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (quantity > this.originalQuantity) {
            throw new IllegalArgumentException("Cannot increase quantity beyond original quantity");
        }
        this.quantity = quantity;
    }

    public int getOriginalQuantity() {
        return originalQuantity;
    }

    public double getPrice() {
        return price;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public double getTotalValue() {
        return price * quantity;
    }

    public boolean isCompleted() {
        return status == OrderStatus.COMPLETED;
    }

    public boolean isCancelled() {
        return status == OrderStatus.CANCELLED;
    }

    public double getRemainingValue() {
        return price * quantity;
    }

    public double getFilledValue() {
        return price * (originalQuantity - quantity);
    }

    public boolean isPartiallyFilled() {
        return quantity < originalQuantity && quantity > 0;
    }
} 