package com.foodorder.model.order;

import com.foodorder.model.common.Printable;
import com.foodorder.model.menu.MenuItem;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ENCAPSULATION:
 *    - Private attributes (item, quantity, specialInstructions).
 *    - Protected access and defensive mutators for quantities.
 * 2. COMPOSITION / AGGREGATION:
 *    - Wraps a reference to an abstract `MenuItem`.
 * 3. POLYMORPHISM:
 *    - `getSubtotal()` delegates to `item.calculatePrice()`, dynamically
 *      executing the specific price logic of whichever subclass is wrapped!
 * =========================================================================
 */
public class OrderItem implements Printable {

    private final MenuItem item;
    private int quantity;
    private String specialInstructions;

    /**
     * Parameterized constructor.
     */
    public OrderItem(MenuItem item, int quantity, String specialInstructions) {
        if (item == null) {
            throw new IllegalArgumentException("Menu item cannot be null in OrderItem.");
        }
        this.item = item;
        setQuantity(quantity);
        this.specialInstructions = (specialInstructions != null) ? specialInstructions.trim() : "";
    }

    /**
     * Overloaded constructor without special instructions.
     * Demonstrates Compile-Time Polymorphism.
     */
    public OrderItem(MenuItem item, int quantity) {
        this(item, quantity, "");
    }

    /**
     * Overloaded constructor defaulting quantity to 1.
     */
    public OrderItem(MenuItem item) {
        this(item, 1, "");
    }

    // -------------------------------------------------------------------------
    // Polymorphic Calculation
    // -------------------------------------------------------------------------

    /**
     * Computes line item subtotal using the polymorphic item unit price.
     */
    public double getSubtotal() {
        return item.calculatePrice() * quantity;
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Order quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public void addQuantity(int amount) {
        if (amount > 0) {
            this.quantity += amount;
        }
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = (specialInstructions != null) ? specialInstructions.trim() : "";
    }

    @Override
    public String toFormattedString() {
        String base = String.format("%-22s x%-2d @ ₱%7.2f = ₱%8.2f",
                item.getName(), quantity, item.calculatePrice(), getSubtotal());
        if (!specialInstructions.isEmpty()) {
            base += " [Note: " + specialInstructions + "]";
        }
        return base;
    }

    @Override
    public String toString() {
        return toFormattedString();
    }
}
