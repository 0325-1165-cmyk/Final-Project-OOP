package com.foodorder.model.order;

/**
 * Lifecycle states of an order.
 */
public enum OrderStatus {
    PENDING("⏳ Pending"),
    PREPARING("🍳 In Preparation"),
    READY("🔔 Ready for Pickup/Serving"),
    OUT_FOR_DELIVERY("🛵 Out for Delivery"),
    COMPLETED("✅ Completed & Served"),
    CANCELLED("❌ Cancelled");

    private final String display;

    OrderStatus(String display) {
        this.display = display;
    }

    public String getDisplay() {
        return display;
    }

    @Override
    public String toString() {
        return display;
    }
}
