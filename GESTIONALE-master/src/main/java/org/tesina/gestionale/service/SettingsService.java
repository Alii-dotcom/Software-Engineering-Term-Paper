package org.tesina.gestionale.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.tesina.gestionale.model.Settings;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class SettingsService {
    private static final String FILE_NAME = "settings.json";
    private static SettingsService instance;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private Settings settings = new Settings();

    private SettingsService() {
        boolean exists = Files.exists(Path.of(FILE_NAME));
        if (exists) {
            load();
        } else {
            save();
        }
    }

    public static synchronized SettingsService getInstance() {
        if (instance == null) {
            instance = new SettingsService();
        }
        return instance;
    }

    public double getK() { return settings.getK(); }

    public void setK(double k) {
        if (k < 0) throw new IllegalArgumentException("K non può essere negativo");
        settings.setK(k);
        save();
    }

    public double getDefaultFido() { return settings.getDefaultFido(); }

    public void setDefaultFido(double fido) {
        if (fido < 0) throw new IllegalArgumentException("Il FIDO non può essere negativo");
        settings.setDefaultFido(fido);
        save();
    }

    public boolean isFidoMigrated() { return settings.isFidoMigrated(); }

    public void markFidoMigrated() {
        settings.setFidoMigrated(true);
        save();
    }

    private void load() {
        try (Reader reader = Files.newBufferedReader(Path.of(FILE_NAME))) {
            Settings loaded = gson.fromJson(reader, Settings.class);
            if (loaded != null) {
                settings = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Errore nel caricamento di " + FILE_NAME + ": " + e.getMessage());
        }
    }

    private void save() {
        try (Writer writer = Files.newBufferedWriter(Path.of(FILE_NAME))) {
            gson.toJson(settings, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}