package com.foodorder.model.menu;

import com.foodorder.model.common.Identifiable;
import com.foodorder.model.common.Printable;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Abstract class defining the fundamental blueprint of all menu items.
 *    - Declares abstract methods `calculatePrice()`, `getItemType()`, and
 *      `getSpecificDetails()` that concrete subclasses must implement.
 *    - Implements `Identifiable<String>` and `Printable` interfaces.
 * 2. ENCAPSULATION:
 *    - Strict private fields (id, name, description, basePrice, stock, category).
 *    - Controlled access through public getters and validated setters.
 *    - Defensive business validation on price, name, and stock mutation.
 * =========================================================================
 */
public abstract class MenuItem implements Identifiable<String>, Printable {

    private final String id;
    private String name;
    private String description;
    private double basePrice;
    private int stock;
    private Category category;

    /**
     * Fully-parameterized constructor.
     */
    public MenuItem(String id, String name, String description, double basePrice, int stock, Category category) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu item ID cannot be null or empty.");
        }
        this.id = id.trim().toUpperCase();
        setName(name);
        setDescription(description);
        setBasePrice(basePrice);
        setStock(stock);
        setCategory(category);
    }

    /**
     * Overloaded constructor with default description and category.
     * Demonstrates Compile-Time Polymorphism (Constructor Overloading).
     */
    public MenuItem(String id, String name, double basePrice, int stock, Category category) {
        this(id, name, "Delicious food prepared fresh to order.", basePrice, stock, category);
    }

    // -------------------------------------------------------------------------
    // Abstract Methods (ABSTRACTION)
    // -------------------------------------------------------------------------

    /**
     * Calculates the unit price for this item.
     * Concrete subclasses may override this based on size, custom options, or bundled items.
     *
     * @return The final unit price of the item.
     */
    public abstract double calculatePrice();

    /**
     * Returns the human-readable product classification type.
     */
    public abstract String getItemType();

    /**
     * Returns item-specific attributes (e.g. spice level, size, calories).
     */
    public abstract String getSpecificDetails();

    // -------------------------------------------------------------------------
    // Encapsulated Business Methods
    // -------------------------------------------------------------------------

    /**
     * Checks if the item is currently available in stock.
     */
    public boolean isAvailable() {
        return this.stock > 0;
    }

    /**
     * Safely reduces the stock quantity by a given amount.
     * Encapsulates stock reduction invariant.
     *
     * @param quantity Number of units ordered.
     * @return true if stock was successfully deducted, false if insufficient stock.
     */
    public synchronized boolean reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reduce must be positive.");
        }
        if (this.stock >= quantity) {
            this.stock -= quantity;
            return true;
        }
        return false;
    }

    /**
     * Restocks the item with additional inventory.
     *
     * @param additionalUnits Units to add.
     */
    public synchronized void restock(int additionalUnits) {
        if (additionalUnits <= 0) {
            throw new IllegalArgumentException("Restock units must be greater than zero.");
        }
        this.stock += additionalUnits;
    }

    // -------------------------------------------------------------------------
    // Getters and Setters with Validation (ENCAPSULATION)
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
            throw new IllegalArgumentException("Item name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description != null) ? description.trim() : "";
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice < 0.0) {
            throw new IllegalArgumentException("Base price cannot be negative.");
        }
        this.basePrice = basePrice;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stock = stock;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null.");
        }
        this.category = category;
    }

    // -------------------------------------------------------------------------
    // Printable Implementation
    // -------------------------------------------------------------------------

    @Override
    public String toFormattedString() {
        return String.format("[%s] %-22s | Type: %-9s | Price: ₱%7.2f | Stock: %3d | %s",
                id, name, getItemType(), calculatePrice(), stock, getSpecificDetails());
    }

    @Override
    public String toString() {
        return String.format("%s (₱%.2f)", name, calculatePrice());
    }
}
