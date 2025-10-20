package com.example.warehouse.observer;

import com.example.warehouse.model.Product;

public interface StockObserver {
    // use a clear name and stick to this everywhere
    void onLowStock(Product product);
}
