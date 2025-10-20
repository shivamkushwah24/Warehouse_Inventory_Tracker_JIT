package com.example.warehouse.model;

public class Product {
    private final String id;
    private final String name;
    private int quantity;
    private final int threshold;

    public Product(String id, String name, int quantity, int threshold) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.threshold = threshold;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public synchronized int getQuantity() { return quantity; }
    public int getThreshold() { return threshold; }

    public synchronized void increase(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Amount must be positive");
        quantity += amount;
    }

    public synchronized void decrease(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Amount must be positive");
        if (amount > quantity) throw new IllegalArgumentException("Insufficient stock");
        quantity -= amount;
    }

    public boolean isBelowThreshold() {
        return getQuantity() < threshold;
    }

    @Override
    public String toString() {
        return String.format("%s (id=%s, qty=%d, threshold=%d)", name, id, quantity, threshold);
    }
}
