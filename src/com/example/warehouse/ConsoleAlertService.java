package com.example.warehouse;

public class ConsoleAlertService implements AlertService {
    @Override
    public void onStockLow(Product product) {
        System.out.printf("Restock Alert -> Low stock for %s (id=%s) — only %d left!%n",
                product.getName(), product.getId(), product.getQuantity());
    }
}
