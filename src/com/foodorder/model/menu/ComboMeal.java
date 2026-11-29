package com.foodorder.model.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `MenuItem`, treating a combo as a first-class orderable item.
 * 2. COMPOSITION / AGGREGATION:
 *    - Has-A relationship: encapsulates a collection of `MenuItem` objects.
 * 3. POLYMORPHISM:
 *    - Overrides `calculatePrice()`: dynamically sums the prices of included items
 *      and applies the combo bundle discount rate.
 *    - Overrides `isAvailable()`: combo is available ONLY if ALL included items have stock!
 * 4. ENCAPSULATION:
 *    - Items list is encapsulated; returns unmodifiable copy.
 * =========================================================================
 */
public class ComboMeal extends MenuItem {

    private final List<MenuItem> includedItems;
    private double discountRate; // e.g., 0.15 for 15% combo bundle savings

    /**
     * Parameterized constructor.
     */
    public ComboMeal(String id, String name, String description, double discountRate, int stock) {
        super(id, name, description, 0.0, stock, Category.COMBO);
        this.includedItems = new ArrayList<>();
        setDiscountRate(discountRate);
    }

    /**
     * Overloaded constructor.
     */
    public ComboMeal(String id, String name, double discountRate, int stock) {
        this(id, name, "Value combo bundle with special meal discount.", discountRate, stock);
    }

    // -------------------------------------------------------------------------
    // Composition Management (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public void addIncludedItem(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Included item cannot be null.");
        }
        this.includedItems.add(item);
    }

    public List<MenuItem> getIncludedItems() {
        return Collections.unmodifiableList(includedItems);
    }

    // -------------------------------------------------------------------------
    // Polymorphic Method Implementations
    // -------------------------------------------------------------------------

    /**
     * Polymorphic Price Calculation:
     * Sum of prices of individual items minus bundle discount.
     */
    @Override
    public double calculatePrice() {
        double rawTotal = 0.0;
        for (MenuItem item : includedItems) {
            rawTotal += item.calculatePrice(); // Polymorphic dispatch
        }
        return Math.max(0.0, rawTotal * (1.0 - discountRate));
    }

    /**
     * Overrides base availability check:
     * Combo is only available if combo stock > 0 AND all components have stock!
     */
    @Override
    public boolean isAvailable() {
        if (getStock() <= 0) {
            return false;
        }
        for (MenuItem item : includedItems) {
            if (!item.isAvailable()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getItemType() {
        return "Value Combo";
    }

    @Override
    public String getSpecificDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Includes (%d items, %.0f%% off): [", includedItems.size(), discountRate * 100));
        for (int i = 0; i < includedItems.size(); i++) {
            sb.append(includedItems.get(i).getName());
            if (i < includedItems.size() - 1) {
                sb.append(" + ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public double getDiscountRate() {
        return discountRate;
    }

    public void setDiscountRate(double discountRate) {
        if (discountRate < 0.0 || discountRate > 1.0) {
            throw new IllegalArgumentException("Discount rate must be between 0.0 (0%) and 1.0 (100%).");
        }
        this.discountRate = discountRate;
    }
}
