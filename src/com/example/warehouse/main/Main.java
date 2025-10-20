package com.example.warehouse.main;

import com.example.warehouse.model.Product;
import com.example.warehouse.observer.AlertService;
import com.example.warehouse.persistence.FilePersistence;
import com.example.warehouse.service.Warehouse;

import java.io.File;

public class Main {
    public static void main(String[] args) throws Exception {
        Warehouse warehouse = new Warehouse();
        warehouse.addObserver(new AlertService());

        File persist = new File("inventory.txt");
        FilePersistence.loadInventory(persist, warehouse);

        
        try { warehouse.addProduct(new Product("P001", "Laptop", 0, 5)); } catch (Exception ignored) {}
        try { warehouse.addProduct(new Product("P002", "Mouse", 10, 3)); } catch (Exception ignored) {}

        warehouse.receiveShipment("P001", 10);   // now 10
        warehouse.fulfillOrder("P001", 10);
;     

        FilePersistence.saveInventory(persist, warehouse.getAllProducts());
    }
}
