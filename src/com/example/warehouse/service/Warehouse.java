package com.example.warehouse.service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import com.example.warehouse.model.Product;
import com.example.warehouse.observer.StockObserver;

public class Warehouse {
    private final Map<String, Product> inventory = new ConcurrentHashMap<>();
    private final List<StockObserver> observers = Collections.synchronizedList(new ArrayList<>());

    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(StockObserver observer) {
        observers.remove(observer);
    }

    public void addProduct(Product p) {
        if (p == null) throw new IllegalArgumentException("Product null");
        if (inventory.putIfAbsent(p.getId(), p) != null) {
            throw new IllegalArgumentException("Product already exists: " + p.getId());
        }
    }

    public Product getProduct(String id) {
        return inventory.get(id);
    }

    public Map<String, Product> getAllProducts() {
        return Collections.unmodifiableMap(inventory);
    }

    public void receiveShipment(String productId, int amount) {
        Product p = inventory.get(productId);
        if (p == null) throw new NoSuchElementException("Product not found: " + productId);
        p.increase(amount);
        System.out.printf("Shipment received for %s: +%d (now %d)%n", p.getName(), amount, p.getQuantity());
    }

    public void fulfillOrder(String productId, int amount) {
        Product p = inventory.get(productId);
        if (p == null) throw new NoSuchElementException("Product not found: " + productId);
        p.decrease(amount);
        System.out.printf("Order fulfilled for %s: -%d (now %d)%n", p.getName(), amount, p.getQuantity());
        if (p.isBelowThreshold()) notifyObservers(p);
    }

    private void notifyObservers(Product p) {
        List<StockObserver> snapshot;
        synchronized (observers) {
            snapshot = new ArrayList<>(observers);
        }
        for (StockObserver ob : snapshot) {
            try { ob.onLowStock(p); } catch (Exception e) { System.err.println("Observer error: " + e.getMessage()); }
        }
    }
}
