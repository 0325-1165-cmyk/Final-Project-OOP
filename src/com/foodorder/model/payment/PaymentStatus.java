package com.foodorder.model.payment;

/**
 * Payment processing transaction statuses.
 */
public enum PaymentStatus {
    PENDING("⏳ Pending"),
    SUCCESSFUL("✅ Successful"),
    FAILED("❌ Failed"),
    REFUNDED("🔄 Refunded");

    private final String display;

    PaymentStatus(String display) {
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
