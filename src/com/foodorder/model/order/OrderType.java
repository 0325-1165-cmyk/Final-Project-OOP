package com.foodorder.model.order;

/**
 * Supported fulfillment dining options.
 */
public enum OrderType {
    DINE_IN("Dine-In", "Table service at the restaurant"),
    TAKE_OUT("Take-Out", "Packaged for takeaway pickup"),
    DELIVERY("Delivery", "Door-to-door courier delivery");

    private final String label;
    private final String description;

    OrderType(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return label;
    }
}
