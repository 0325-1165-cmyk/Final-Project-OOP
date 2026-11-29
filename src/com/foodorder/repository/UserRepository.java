package com.foodorder.repository;

import com.foodorder.model.user.Admin;
import com.foodorder.model.user.Customer;
import com.foodorder.model.user.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository specialized for user management.
 * Demonstrates Inheritance by extending `InMemoryRepository`.
 */
public class UserRepository extends InMemoryRepository<User, String> {

    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        for (User u : storage.values()) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    public Optional<User> findByEmailOrUsername(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) return Optional.empty();
        String cleaned = identifier.trim().toLowerCase();
        for (User u : storage.values()) {
            if (u.getEmail().equalsIgnoreCase(cleaned) ||
                (u.getUsername() != null && u.getUsername().equalsIgnoreCase(cleaned))) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    public boolean existsByEmailOrUsername(String email, String username) {
        for (User u : storage.values()) {
            if (email != null && u.getEmail().equalsIgnoreCase(email.trim())) {
                return true;
            }
            if (username != null && u.getUsername() != null && u.getUsername().equalsIgnoreCase(username.trim())) {
                return true;
            }
        }
        return false;
    }

    public List<Customer> findCustomers() {
        List<Customer> list = new ArrayList<>();
        for (User u : storage.values()) {
            if (u instanceof Customer) {
                list.add((Customer) u);
            }
        }
        return list;
    }

    public List<Admin> findAdmins() {
        List<Admin> list = new ArrayList<>();
        for (User u : storage.values()) {
            if (u instanceof Admin) {
                list.add((Admin) u);
            }
        }
        return list;
    }
}
