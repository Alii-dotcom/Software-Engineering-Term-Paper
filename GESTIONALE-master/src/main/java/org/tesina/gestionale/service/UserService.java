package org.tesina.gestionale.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.tesina.gestionale.model.Role;
import org.tesina.gestionale.model.User;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Comparator;

public class UserService {
    private static final String FILE_NAME = "users.json";
    private static final String PASSWORD_ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"; // no look-alike characters
    private static final SecureRandom RANDOM = new SecureRandom();

    private static UserService instance;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private Map<String, User> users = new LinkedHashMap<>();

    private UserService() {
        boolean firstRun = !Files.exists(Path.of(FILE_NAME));
        load();
        if (firstRun) {
            seedDefaultUsers();
        }
    }

    public static synchronized UserService getInstance() {
        if (instance == null) {
            instance = new UserService();
        }
        return instance;
    }

    // ---------- Authentication ----------

    public Optional<User> authenticate(String username, String password) {
        if (username == null || password == null) return Optional.empty();
        User user = users.get(username.trim().toLowerCase(Locale.ROOT));
        if (user != null && PasswordHasher.verify(password, user.getPasswordHash())) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    // ---------- User management ----------

    public List<User> getAllUsers() {
        return users.values().stream()
                .sorted(Comparator.comparing(User::getUsername))
                .toList();
    }

    /** Username that createUser() would assign (name + first two letters of the surname). */
    public String suggestUsername(String name, String surname) {
        return generateUsername(name, surname, users.keySet());
    }

    /**
     * Creates and saves a user. customUsername == null/blank -> automatic username.
     * The password is stored only as a hash.
     */
    public synchronized User createUser(String name, String surname, String email, Role role,
                                        String customUsername, String plainPassword) {
        User user = buildUser(name, surname, email, role, customUsername, plainPassword);
        users.put(user.getUsername(), user);
        save();
        return user;
    }

    private User buildUser(String name, String surname, String email, Role role,
                           String customUsername, String plainPassword) {
        if (name == null || name.isBlank() || surname == null || surname.isBlank()) {
            throw new IllegalArgumentException("Nome e cognome sono obbligatori");
        }
        if (email == null || !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Email non valida");
        }
        if (role == null) {
            throw new IllegalArgumentException("Seleziona un ruolo");
        }
        if (plainPassword == null || plainPassword.length() < 8) {
            throw new IllegalArgumentException("La password deve avere almeno 8 caratteri");
        }

        String username;
        if (customUsername == null || customUsername.isBlank()) {
            username = generateUsername(name, surname, users.keySet());
        } else {
            username = customUsername.trim().toLowerCase(Locale.ROOT);
            if (users.containsKey(username)) {
                throw new IllegalArgumentException("Username già esistente");
            }
        }
        return new User(name.trim(), surname.trim(), username,
                PasswordHasher.hash(plainPassword), email.trim(), role);
    }

    // ---------- Username / password generation (static so they can be unit tested) ----------

    /** name + first two letters of the surname, lowercase, no accents; adds 2, 3... on clashes. */
    public static String generateUsername(String name, String surname, Set<String> existing) {
        String n = onlyLetters(name);
        String s = onlyLetters(surname);
        if (n.isEmpty()) {
            throw new IllegalArgumentException("Il nome deve contenere lettere");
        }
        String base = n + (s.length() >= 2 ? s.substring(0, 2) : s);
        String candidate = base;
        int i = 2;
        while (existing.contains(candidate)) {
            candidate = base + i++;
        }
        return candidate;
    }

    private static String onlyLetters(String text) {
        String normalized = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z]", "")
                .toLowerCase(Locale.ROOT);
    }

    public static String randomPassword() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(PASSWORD_ALPHABET.charAt(RANDOM.nextInt(PASSWORD_ALPHABET.length())));
        }
        return sb.toString();
    }

    // ---------- Persistence ----------

    private void load() {
        Path path = Path.of(FILE_NAME);
        if (!Files.exists(path)) return;
        try (Reader reader = Files.newBufferedReader(path)) {
            Type type = new TypeToken<LinkedHashMap<String, User>>() {}.getType();
            Map<String, User> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                users = loaded;
            }
            System.out.println("Utenti caricati: " + users.size());
        } catch (IOException | RuntimeException e) {
            System.out.println("Errore nel caricamento di " + FILE_NAME + ": " + e.getMessage());
        }
    }

    private void save() {
        try (Writer writer = Files.newBufferedWriter(Path.of(FILE_NAME))) {
            gson.toJson(users, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- First run ----------

    private void seedDefaultUsers() {
        System.out.println("=== PRIMO AVVIO: utenti iniziali (password mostrate UNA SOLA VOLTA) ===");
        seedUser("Alice", "Menozzi", "alicemenozzi@azienda.com", Role.SALES_OPERATOR);
        seedUser("Manuela", "Menozzi", "manuelamenozzi@azienda.com", Role.WAREHOUSE_MANAGER);
        seedUser("Giuseppe", "Verdi", "giuseppeverdi@azienda.com", Role.ADMIN);
        save();
        System.out.println("=== Per rigenerarli, chiudi l'app e cancella users.json ===");
    }

    private void seedUser(String name, String surname, String email, Role role) {
        String password = randomPassword();
        User user = buildUser(name, surname, email, role, null, password);
        users.put(user.getUsername(), user);
        System.out.println(user.getUsername() + "  /  " + password + "   (" + role.getLabel() + ")");
    }
}