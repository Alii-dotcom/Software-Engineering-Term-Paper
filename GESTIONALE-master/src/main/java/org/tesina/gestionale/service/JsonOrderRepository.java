package org.tesina.gestionale.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.tesina.gestionale.model.Order;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonOrderRepository implements OrderRepository {
    private static final String FILE_NAME = "orders.json";
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private Map<String, Order> orders = new LinkedHashMap<>();

    public JsonOrderRepository() {
        load();
    }

    @Override
    public synchronized List<Order> findAll() {
        return new ArrayList<>(orders.values());
    }

    @Override
    public synchronized List<Order> findByClient(String clientCode) {
        return orders.values().stream()
                .filter(o -> o.getClientCode().equals(clientCode))
                .toList();
    }

    @Override
    public synchronized void save(Order order) {
        orders.put(order.getOrderId(), order);
        write();
    }

    @Override
    public synchronized void saveAll(Collection<Order> toSave) {
        for (Order o : toSave) {
            orders.put(o.getOrderId(), o);
        }
        write();
    }

    @Override
    public synchronized long nextSequence() {
        return orders.values().stream().mapToLong(Order::getSeq).max().orElse(999) + 1;
    }

    private void load() {
        Path path = Path.of(FILE_NAME);
        if (!Files.exists(path)) return;
        try (Reader reader = Files.newBufferedReader(path)) {
            Type type = new TypeToken<LinkedHashMap<String, Order>>() {}.getType();
            Map<String, Order> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                orders = loaded;
            }
            System.out.println("Ordini caricati: " + orders.size());
        } catch (IOException | RuntimeException e) {
            System.out.println("Errore nel caricamento di " + FILE_NAME + ": " + e.getMessage());
        }
    }

    private void write() {
        try (Writer writer = Files.newBufferedWriter(Path.of(FILE_NAME))) {
            gson.toJson(orders, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}