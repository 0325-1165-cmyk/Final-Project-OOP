package com.foodorder.model.menu;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `MenuItem` for dessert-specific products.
 * 2. POLYMORPHISM:
 *    - Overrides `calculatePrice()`, `getItemType()`, and `getSpecificDetails()`.
 * 3. ENCAPSULATION:
 *    - Private attributes (calories, glutenFree, containsDairy) with validated access.
 * =========================================================================
 */
public class DessertItem extends MenuItem {

    private int calories;
    private boolean glutenFree;
    private boolean containsDairy;

    /**
     * Fully-parameterized constructor.
     */
    public DessertItem(String id, String name, String description, double basePrice, int stock,
                       int calories, boolean glutenFree, boolean containsDairy) {
        super(id, name, description, basePrice, stock, Category.DESSERT);
        setCalories(calories);
        this.glutenFree = glutenFree;
        this.containsDairy = containsDairy;
    }

    /**
     * Overloaded constructor.
     */
    public DessertItem(String id, String name, double basePrice, int stock) {
        this(id, name, "Sweet and decadent dessert treat.", basePrice, stock, 350, false, true);
    }

    // -------------------------------------------------------------------------
    // Polymorphic Method Implementations
    // -------------------------------------------------------------------------

    @Override
    public double calculatePrice() {
        return getBasePrice();
    }

    @Override
    public String getItemType() {
        return "Dessert";
    }

    @Override
    public String getSpecificDetails() {
        return String.format("Calories: %3d kcal | %s | %s",
                calories,
                (glutenFree ? "🌾 Gluten-Free" : "🌾 Contains Gluten"),
                (containsDairy ? "🥛 Contains Dairy" : "🌱 Dairy-Free"));
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        if (calories < 0) {
            throw new IllegalArgumentException("Calories cannot be negative.");
        }
        this.calories = calories;
    }

    public boolean isGlutenFree() {
        return glutenFree;
    }

    public void setGlutenFree(boolean glutenFree) {
        this.glutenFree = glutenFree;
    }

    public boolean isContainsDairy() {
        return containsDairy;
    }

    public void setContainsDairy(boolean containsDairy) {
        this.containsDairy = containsDairy;
    }
}
