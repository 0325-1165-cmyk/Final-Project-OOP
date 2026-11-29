package com.foodorder.service;

import com.foodorder.model.user.Admin;
import com.foodorder.model.user.Customer;
import com.foodorder.model.user.CustomerType;
import com.foodorder.model.user.User;
import com.foodorder.repository.UserRepository;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * =========================================================================
 * Service handling user authentication and stateful CLI session management.
 * Demonstrates Encapsulation of session credentials.
 * =========================================================================
 */
public class AuthService {

    private final UserRepository userRepository;
    private final AtomicInteger customerSequence = new AtomicInteger(100);
    private User currentUser;
    private com.foodorder.storage.FileDatabaseManager dbManager;

    public AuthService(UserRepository userRepository, com.foodorder.storage.FileDatabaseManager dbManager) {
        this.userRepository = userRepository;
        this.dbManager = dbManager;
        int maxId = 100;
        for (Customer c : userRepository.findCustomers()) {
            if (c.getId() != null && c.getId().startsWith("CUST-")) {
                try {
                    int val = Integer.parseInt(c.getId().substring(5).trim());
                    if (val > maxId) maxId = val;
                } catch (Exception ignored) {}
            }
        }
        this.customerSequence.set(maxId);
    }

    public AuthService(UserRepository userRepository) {
        this(userRepository, null);
    }

    public Optional<User> login(String identifier, String password) {
        if (identifier == null || password == null) {
            return Optional.empty();
        }
        Optional<User> userOpt = userRepository.findByEmailOrUsername(identifier);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Verify password or admin pin
            if (user.verifyPassword(password)) {
                this.currentUser = user;
                return Optional.of(user);
            }
            if (user instanceof Admin) {
                Admin admin = (Admin) user;
                if (admin.verifyPin(password)) {
                    this.currentUser = admin;
                    return Optional.of(admin);
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> loginAsAdmin(String email, String pin) {
        return login(email, pin);
    }

    public Customer registerCustomer(String name, String email, String username, String password, String phone, CustomerType type) {
        if (userRepository.existsByEmailOrUsername(email, username)) {
            throw new IllegalArgumentException("An account with this email or username already exists.");
        }
        String id = "CUST-" + customerSequence.incrementAndGet();
        Customer customer = new Customer(id, name, email, username, password, phone, type, 50); // Welcome bonus 50 pts
        userRepository.save(customer);
        if (dbManager != null) {
            dbManager.saveUsers(userRepository.findAll());
        }
        this.currentUser = customer;
        return customer;
    }

    public Customer registerCustomer(String name, String email, String phone, CustomerType type) {
        String username = (email != null && email.contains("@")) ? email.split("@")[0] : "user" + System.currentTimeMillis() % 1000;
        return registerCustomer(name, email, username, "user123", phone, type);
    }

    public Optional<Customer> loginAsCustomer(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent() && userOpt.get() instanceof Customer) {
            Customer customer = (Customer) userOpt.get();
            this.currentUser = customer;
            return Optional.of(customer);
        }
        return Optional.empty();
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdminLoggedIn() {
        return currentUser != null && currentUser.hasAdminPrivileges();
    }
}
