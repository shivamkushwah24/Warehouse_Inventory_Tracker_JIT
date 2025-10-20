package com.example.warehouse.observer;

import com.example.warehouse.model.Product;

public class AlertService implements StockObserver {
    @Override
    public void onLowStock(Product product) {
        System.out.printf("Restock Alert -> Low stock for %s (id=%s) — only %d left!%n",
                product.getName(), product.getId(), product.getQuantity());
    }
}
