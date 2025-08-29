package org.stockexchange.model;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public class Stock {
    private final UUID id;
    private final String symbol;
    private final String name;
    private final AtomicReference<Double> currentPrice;

    public Stock(String symbol, double initialPrice) {
        this.id = UUID.randomUUID();
        this.symbol = symbol;
        this.name = "";
        this.currentPrice = new AtomicReference<>(initialPrice);
    }

    public UUID getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getCurrentPrice() {
        return currentPrice.get();
    }

    public void updatePrice(double newPrice) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        currentPrice.set(newPrice);
    }
} 