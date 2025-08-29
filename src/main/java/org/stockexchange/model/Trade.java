package org.stockexchange.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Trade {
    private final UUID id;
    private final UUID buyOrderId;
    private final UUID sellOrderId;
    private final UUID stockId;
    private final int quantity;
    private final double price;
    private final LocalDateTime executedAt;

    public Trade(UUID buyOrderId, UUID sellOrderId, UUID stockId, int quantity, double price) {
        this.id = UUID.randomUUID();
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.stockId = stockId;
        this.quantity = quantity;
        this.price = price;
        this.executedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getBuyOrderId() {
        return buyOrderId;
    }

    public UUID getSellOrderId() {
        return sellOrderId;
    }

    public UUID getStockId() {
        return stockId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public double getTotalValue() {
        return price * quantity;
    }

    @Override
    public String toString() {
        return String.format("Trade: %d shares at $%.2f", quantity, price);
    }
} 