package com.foodorder.model.menu;

/**
 * Enumeration for portion/cup sizes with associated price multipliers.
 */
public enum Size {
    REGULAR("Regular", 1.00),
    LARGE("Large (+25%)", 1.25),
    JUMBO("Jumbo (+50%)", 1.50);

    private final String label;
    private final double priceMultiplier;

    Size(String label, double priceMultiplier) {
        this.label = label;
        this.priceMultiplier = priceMultiplier;
    }

    public String getLabel() {
        return label;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    @Override
    public String toString() {
        return label;
    }
}
