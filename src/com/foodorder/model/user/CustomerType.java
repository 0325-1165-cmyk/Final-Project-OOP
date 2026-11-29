package com.foodorder.model.user;

/**
 * Customer classification types for personalized perks and discounts.
 */
public enum CustomerType {
    REGULAR("Regular Customer", 0.0),
    STUDENT("Student (10% Discount)", 0.10),
    SENIOR_PWD("Senior / PWD (20% Discount)", 0.20);

    private final String description;
    private final double defaultDiscountRate;

    CustomerType(String description, double defaultDiscountRate) {
        this.description = description;
        this.defaultDiscountRate = defaultDiscountRate;
    }

    public String getDescription() {
        return description;
    }

    public double getDefaultDiscountRate() {
        return defaultDiscountRate;
    }

    @Override
    public String toString() {
        return description;
    }
}
