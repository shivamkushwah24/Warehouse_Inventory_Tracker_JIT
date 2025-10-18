package com.example.warehouse;

import java.io.Serializable;
import java.util.Objects;

public class Product implements Serializable {
    private final String id;
    private final String name;
    private int quantity;
    private final int reorderThreshold;

    public Product(String id, String name, int initialQuantity, int reorderThreshold) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        if (initialQuantity < 0) throw new IllegalArgumentException("Initial quantity cannot be negative");
        if (reorderThreshold < 0) throw new IllegalArgumentException("Threshold cannot be negative");
        this.quantity = initialQuantity;
        this.reorderThreshold = reorderThreshold;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public synchronized int getQuantity() { return quantity; }
    public int getReorderThreshold() { return reorderThreshold; }

    public synchronized void increase(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Amount must be positive");
        quantity += amount;
    }

    public synchronized void decrease(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Amount must be positive");
        if (amount > quantity) throw new IllegalArgumentException("Insufficient stock for product " + id);
        quantity -= amount;
    }

    public boolean isBelowThreshold() {
        return getQuantity() < reorderThreshold;
    }

    @Override
    public String toString() {
        return String.format("Product{id='%s', name='%s', qty=%d, threshold=%d}", id, name, quantity, reorderThreshold);
    }
}
