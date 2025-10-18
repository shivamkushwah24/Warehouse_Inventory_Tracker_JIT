package com.example.warehouse;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws Exception {
        Warehouse warehouse = new Warehouse("MainWarehouse");
        warehouse.addObserver(new ConsoleAlertService());

        // load persisted inventory if exists
        File persist = new File("inventory.txt");
        FilePersistence.loadInventory(persist, warehouse);

        // Add product: Laptop with threshold 5
        Product laptop = new Product("P001", "Laptop", 0, 5);
        try {
            warehouse.addProduct(laptop);
        } catch (IllegalArgumentException e) {
            // already exists from persistence
            System.out.println("Product already existed in inventory file.");
        }

        // Receive shipment +10
        warehouse.receiveShipment("P001", 10); // total = 10

        // Fulfill 6 orders (single thread)
        warehouse.fulfillOrder("P001", 6); // remaining = 4 -> triggers alert

        // Bonus: simulate concurrent updates
        System.out.println("\n--- Simulating concurrent operations ---");
        ExecutorService ex = Executors.newFixedThreadPool(4);
        // two threads fulfilling 2 orders each
        ex.submit(() -> { try { warehouse.fulfillOrder("P001", 2); } catch (Exception e) { System.err.println(e.getMessage()); }});
        ex.submit(() -> { try { warehouse.receiveShipment("P001", 5); } catch (Exception e) { System.err.println(e.getMessage()); }});
        ex.submit(() -> { try { warehouse.fulfillOrder("P001", 3); } catch (Exception e) { System.err.println(e.getMessage()); }});
        ex.submit(() -> { try { warehouse.fulfillOrder("P001", 4); } catch (Exception e) { System.err.println(e.getMessage()); }});

        ex.shutdown();
        ex.awaitTermination(5, TimeUnit.SECONDS);

        // Persist state to file
        FilePersistence.saveInventory(persist, warehouse.listProducts());
        System.out.println("\nInventory saved to " + persist.getAbsolutePath());

        System.out.println("\nFinal inventory:");
        for (Product p : warehouse.listProducts()) {
            System.out.println(p);
        }
    }
}
