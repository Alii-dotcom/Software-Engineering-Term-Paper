package org.tesina.gestionale.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.tesina.gestionale.model.Product;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class WarehouseService {
    private static final String FILE_NAME = "products.txt";
    private Gson gson = new Gson();

    // Salvataggio su file JSON
    public void save(Map<String, Product> products) {
        try (FileWriter writer = new FileWriter(FILE_NAME)) {
            gson.toJson(products, writer);
            System.out.println("Magazzino salvato su " + FILE_NAME);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Caricamento da file JSON
    public Map<String, Product> load() {
        try (FileReader reader = new FileReader(FILE_NAME)) {
            Type type = new TypeToken<HashMap<String, Product>>() {}.getType();
            Map<String, Product> products = gson.fromJson(reader, type);
            System.out.println("Magazzino caricato da " + FILE_NAME);
            return products != null ? products : new HashMap<>();
        } catch (IOException e) {
            System.out.println("Magazzino vuoto creato.");
            return new HashMap<>();
        }
    }
}
