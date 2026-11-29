package com.foodorder.model.user;

import com.foodorder.model.common.Identifiable;
import com.foodorder.model.common.Printable;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Abstract class representing any human user interacting with the system.
 *    - Declares abstract methods `getPermissions()` and `getRoleDescription()`.
 *    - Implements `Identifiable<String>` and `Printable`.
 * 2. ENCAPSULATION:
 *    - Protected/private attributes with validated mutations.
 * =========================================================================
 */
public abstract class User implements Identifiable<String>, Printable {

    private final String id;
    private String name;
    private String email;
    private String username;
    private String password;

    public User(String id, String name, String email, String username, String password) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be blank.");
        }
        this.id = id.trim();
        setName(name);
        setEmail(email);
        setUsername(username);
        setPassword(password);
    }

    public User(String id, String name, String email) {
        this(id, name, email, email != null ? email.split("@")[0] : id, "password123");
    }

    // -------------------------------------------------------------------------
    // Abstract Methods (ABSTRACTION)
    // -------------------------------------------------------------------------

    public abstract String getRoleDescription();

    public abstract boolean hasAdminPrivileges();

    // -------------------------------------------------------------------------
    // Security & Authentication Methods (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public boolean verifyPassword(String inputPassword) {
        if (inputPassword == null || this.password == null) {
            return false;
        }
        return this.password.equals(inputPassword.trim());
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (ENCAPSULATION)
    // -------------------------------------------------------------------------

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("User name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        this.email = email.trim();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = (username != null && !username.trim().isEmpty())
                ? username.trim().toLowerCase()
                : (this.email != null ? this.email.split("@")[0].toLowerCase() : "user");
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be blank.");
        }
        this.password = password.trim();
    }

    @Override
    public String toFormattedString() {
        return String.format("[%s] %-18s | Username: %-15s | Email: %-22s | Role: %s",
                id, name, username, email, getRoleDescription());
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", name, getRoleDescription());
    }
}
