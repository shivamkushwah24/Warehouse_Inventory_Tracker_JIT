package com.example.warehouse;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Warehouse {
    private final String name;
    // thread-safe map
    private final Map<String, Product> inventory = new ConcurrentHashMap<>();
    // observers that want alerts
    private final List<AlertService> observers = Collections.synchronizedList(new ArrayList<>());

    public Warehouse(String name) { this.name = name; }

    public String getName() { return name; }

    public void addObserver(AlertService observer) {
        observers.add(observer);
    }

    public void removeObserver(AlertService observer) {
        observers.remove(observer);
    }

    private void notifyObservers(Product p) {
        // copy to avoid ConcurrentModification
        List<AlertService> snapshot;
        synchronized (observers) {
            snapshot = new ArrayList<>(observers);
        }
        for (AlertService observer : snapshot) {
            try {
                observer.onStockLow(p);
            } catch (Exception e) {
                System.err.println("Observer error: " + e.getMessage());
            }
        }
    }

    // add new product (no direct field access)
    public void addProduct(Product product) {
        Objects.requireNonNull(product);
        if (inventory.putIfAbsent(product.getId(), product) != null) {
            throw new IllegalArgumentException("Product with id already exists: " + product.getId());
        }
    }

    public Product getProduct(String productId) {
        return inventory.get(productId);
    }

    public Collection<Product> listProducts() {
        return Collections.unmodifiableCollection(inventory.values());
    }

    // receive shipments -> increase
    public void receiveShipment(String productId, int amount) {
        Product p = inventory.get(productId);
        if (p == null) throw new NoSuchElementException("Product not found: " + productId);
        p.increase(amount);
        // if previously below threshold but now above => no alert; alerts only when falling below
        System.out.printf("Shipment received for %s: +%d (now %d)%n", p.getName(), amount, p.getQuantity());
    }

    // fulfill order -> decrease; if insufficient stock, throw
    public void fulfillOrder(String productId, int amount) {
        Product p = inventory.get(productId);
        if (p == null) throw new NoSuchElementException("Product not found: " + productId);
        try {
            p.decrease(amount);
            System.out.printf("Order fulfilled for %s: -%d (now %d)%n", p.getName(), amount, p.getQuantity());
            if (p.isBelowThreshold()) {
                notifyObservers(p);
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Cannot fulfill order: " + e.getMessage());
        }
    }
}
