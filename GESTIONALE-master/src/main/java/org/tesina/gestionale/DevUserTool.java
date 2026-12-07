package org.tesina.gestionale;

import org.tesina.gestionale.model.Role;
import org.tesina.gestionale.model.User;
import org.tesina.gestionale.service.UserService;

import java.util.Scanner;

/** Developer-only console tool: create a user with custom username / password. */
public class DevUserTool {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        UserService service = UserService.getInstance();
        try {
            System.out.println("=== Strumento sviluppatore: nuovo utente ===");
            System.out.print("Nome: ");
            String name = in.nextLine();
            System.out.print("Cognome: ");
            String surname = in.nextLine();
            System.out.print("Email: ");
            String email = in.nextLine();
            System.out.println("Ruolo: 1 = Operatore vendite, 2 = Addetto di magazzino, 3 = Amministratore");
            System.out.print("Scelta: ");
            Role role = Role.values()[Integer.parseInt(in.nextLine().trim()) - 1];
            System.out.print("Username (vuoto = automatico, es. " + service.suggestUsername(name, surname) + "): ");
            String username = in.nextLine().trim();
            System.out.print("Password (vuoto = casuale): ");
            String password = in.nextLine();
            if (password.isBlank()) {
                password = UserService.randomPassword();
            }
            User user = service.createUser(name, surname, email, role,
                    username.isEmpty() ? null : username, password);
            System.out.println("Creato: " + user.getUsername() + "  /  " + password);
        } catch (RuntimeException e) {
            System.out.println("Errore: " + e.getMessage());
        }
    }
}