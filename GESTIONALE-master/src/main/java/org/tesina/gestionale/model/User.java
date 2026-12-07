package org.tesina.gestionale.model;

public class User {
    private String name;
    private String surname;
    private String username;
    private String passwordHash; // never the plain password
    private String email;
    private Role role;

    public User(String name, String surname, String username, String passwordHash, String email, Role role) {
        this.name = name;
        this.surname = surname;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    @Override
    public String toString() {
        return "User: " + name + " " + surname + " (" + username + ", " + role.getLabel() + ")";
    }
}