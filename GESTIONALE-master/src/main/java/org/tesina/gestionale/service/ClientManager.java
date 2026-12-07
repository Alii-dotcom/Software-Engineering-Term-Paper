package org.tesina.gestionale.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.tesina.gestionale.model.Client;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientManager {
    private static final String FILE_NAME = "clientList.json";
    private final Gson gson = new Gson();

    private Map<String, Client> clientsMap = new HashMap<>();
    private int clientCounter = 1000;    // next code number (C1000, C1001...)

    private static ClientManager instance;

    private ClientManager() {
        load();
        migrateDefaultFido();
    }

    public static synchronized ClientManager getInstance() {
        if (instance == null) {
            instance = new ClientManager();
        }
        return instance;
    }

    public void save() {
        try (FileWriter writer = new FileWriter(FILE_NAME)) {
            gson.toJson(clientsMap, writer);
            System.out.println("Clienti salvati in: " + new File(FILE_NAME).getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Map<String, Client> load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("Nessun file clienti trovato, lista clienti vuota.");
            clientsMap = new HashMap<>();
            return clientsMap;
        }
        try (FileReader reader = new FileReader(file)) {
            Type type = new TypeToken<HashMap<String, Client>>() {}.getType();
            Map<String, Client> loaded = gson.fromJson(reader, type);
            clientsMap = (loaded != null) ? loaded : new HashMap<>();

            clientsMap.keySet().stream()
                    .map(k -> Integer.parseInt(k.substring(1)))
                    .max(Integer::compareTo)
                    .ifPresent(max -> clientCounter = max + 1);
            System.out.println("Clienti caricati da " + FILE_NAME + ": " + clientsMap.size());
        } catch (IOException | RuntimeException e) {
            System.out.println("Errore nel caricamento di " + FILE_NAME + ": " + e.getMessage());
        }
        return clientsMap;
    }

    /** One-time step: clients saved before FIDO existed have fidoX = 0, give them the default limit. */
    private void migrateDefaultFido() {
        SettingsService settings = SettingsService.getInstance();
        if (settings.isFidoMigrated()) return;

        boolean changed = false;
        for (Client c : clientsMap.values()) {
            if (c.getFidoX() == 0 && !c.isBlacklisted()) {
                c.setFidoX(settings.getDefaultFido());
                changed = true;
            }
        }
        if (changed) {
            save();
        }
        settings.markFidoMigrated();
    }

    public Client addClient(String name, String address, String city, String region,
                            String state, String cap, String pIva, String iban) {
        String clientCode = generateClientCode();
        Client newClient = new Client(name, address, city, region, state, cap, pIva, iban);
        newClient.setClientCode(clientCode);
        newClient.setFidoX(SettingsService.getInstance().getDefaultFido());
        clientsMap.put(clientCode, newClient);
        System.out.println("Cliente salvato: " + clientCode + " - " + name);
        return newClient;
    }

    public Client getClient(String clientCode) {
        return clientsMap.get(clientCode);
    }

    public List<Client> getAllClients() {
        return clientsMap.values().stream()
                .sorted(Comparator.comparing(Client::getClientCode))
                .toList();
    }

    private String generateClientCode() {
        return "C" + (clientCounter++);
    }
}