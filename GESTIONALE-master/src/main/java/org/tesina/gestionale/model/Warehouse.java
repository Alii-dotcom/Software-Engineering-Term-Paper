package org.tesina.gestionale.model;

import org.tesina.gestionale.service.WarehouseService;

import java.util.List;
import java.util.Map;

public class Warehouse {
    private static Warehouse instance;

    private final Map<String, Product> products;
    private final WarehouseService warehouseService;

    private Warehouse() {
        warehouseService = new WarehouseService();
        products = warehouseService.load();
    }

    public static synchronized Warehouse getInstance() {
        if (instance == null) {
            instance = new Warehouse();
        }
        return instance;
    }

    public void addProduct(Product product) {
        products.put(product.getCod_p(), product);
        save();
    }

    public Product getProduct(String cod_p) {
        return products.get(cod_p);
    }

    public void removeProduct(String cod_p) {
        products.remove(cod_p);
        save();
    }

    public List<Product> getAllProducts() {
        return List.copyOf(products.values());
    }

    /** Persist the current state (call after editing a Product in place). */
    public void save() {
        warehouseService.save(products);
    }

    /** Next free numeric code: highest numeric key + 1. */
    public String nextProductCode() {
        int max = 0;
        for (String key : products.keySet()) {
            try {
                max = Math.max(max, Integer.parseInt(key));
            } catch (NumberFormatException ignored) {
                // non-numeric codes are skipped
            }
        }
        return String.valueOf(max + 1);
    }

    public void showAllProducts() {
        if (products.isEmpty()) {
            System.out.println("Il magazzino è vuoto.");
        } else {
            for (Product p : products.values()) {
                System.out.println(p);
            }
        }
    }
}