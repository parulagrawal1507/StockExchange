package org.stockexchange.model;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class User {
    private final UUID id;
    private final String name;
    private final AtomicLong balanceCents;

    public User(String name, double initialBalance) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.balanceCents = new AtomicLong((long) (initialBalance * 100));
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getBalance() {
        return balanceCents.get() / 100.0;
    }

    public void deductBalance(double amount) {
        long amountCents = (long) (amount * 100);
        while (true) {
            long currentCents = balanceCents.get();
            if (amountCents > currentCents) {
                throw new IllegalStateException("Insufficient balance for user: " + name);
            }
            if (balanceCents.compareAndSet(currentCents, currentCents - amountCents)) {
                break;
            }
        }
    }

    public void addBalance(double amount) {
        long amountCents = (long) (amount * 100);
        while (true) {
            long currentCents = balanceCents.get();
            if (balanceCents.compareAndSet(currentCents, currentCents + amountCents)) {
                break;
            }
        }
    }
} 