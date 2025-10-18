package com.example.warehouse;

import java.io.*;
import java.util.Collection;

public class FilePersistence {
    public static void saveInventory(File file, Collection<Product> products) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (Product p : products) {
                pw.printf("%s|%s|%d|%d%n",
                        p.getId(), p.getName(), p.getQuantity(), p.getReorderThreshold());
            }
        }
    }

    public static void loadInventory(File file, Warehouse warehouse) throws IOException {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length != 4) continue;
                String id = parts[0];
                String name = parts[1];
                int qty = Integer.parseInt(parts[2]);
                int threshold = Integer.parseInt(parts[3]);
                Product p = new Product(id, name, qty, threshold);
                try {
                    warehouse.addProduct(p);
                } catch (IllegalArgumentException ignored) {}
            }
        }
    }
}
