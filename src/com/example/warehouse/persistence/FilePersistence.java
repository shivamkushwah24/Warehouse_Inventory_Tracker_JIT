package com.example.warehouse.persistence;

import java.io.*;
import java.util.Map;
import com.example.warehouse.model.Product;
import com.example.warehouse.service.Warehouse;

public class FilePersistence {
    private static final String FILE_NAME = "inventory.txt";

    
    public static void saveInventory(File file, Map<String, Product> products) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (Product p : products.values()) {
                pw.printf("%s|%s|%d|%d%n", p.getId(), p.getName(), p.getQuantity(), p.getThreshold());
            }
        }
    }

    public static void loadInventory(File file, Warehouse warehouse) throws IOException {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length != 4) continue;
                String id = parts[0];
                String name = parts[1];
                int qty = Integer.parseInt(parts[2]);
                int threshold = Integer.parseInt(parts[3]);
                warehouse.addProduct(new Product(id, name, qty, threshold));
            }
        } catch (NumberFormatException e) {
            System.err.println("Skipping invalid inventory line: " + e.getMessage());
        }
    }
}
