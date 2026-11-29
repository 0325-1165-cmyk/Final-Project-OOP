package com.foodorder.model.menu;

/**
 * Enumeration of food menu categories.
 */
public enum Category {
    MEAL("Meals & Entrees"),
    BEVERAGE("Beverages & Drinks"),
    DESSERT("Desserts & Sweets"),
    COMBO("Value Combos");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
