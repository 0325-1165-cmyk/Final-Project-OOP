package com.foodorder.model.discount;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. POLYMORPHISM:
 *    - Implements `Discount` interface.
 *    - Applies promotional coupon codes with percentage or flat deductions.
 * 2. ENCAPSULATION:
 *    - Encapsulates coupon rules, minimum spend thresholds, and validation.
 * =========================================================================
 */
public class PromoCodeDiscount implements Discount {

    private final String code;
    private final double percentage; // e.g. 0.15 for 15%
    private final double flatAmount;  // e.g. 50.0 for ₱50 off
    private final double minSpend;

    public PromoCodeDiscount(String code, double percentage, double flatAmount, double minSpend) {
        this.code = (code != null) ? code.trim().toUpperCase() : "PROMO";
        this.percentage = Math.max(0.0, percentage);
        this.flatAmount = Math.max(0.0, flatAmount);
        this.minSpend = Math.max(0.0, minSpend);
    }

    @Override
    public double calculateDiscount(double subtotal) {
        if (subtotal < minSpend) {
            return 0.0;
        }
        double calculated = (subtotal * percentage) + flatAmount;
        return Math.min(subtotal, calculated);
    }

    @Override
    public String getDiscountName() {
        return "Promo Code: " + code;
    }

    @Override
    public String getDiscountDescription() {
        if (percentage > 0 && flatAmount > 0) {
            return String.format("%.0f%% + ₱%.2f off (Min spend: ₱%.2f)", percentage * 100, flatAmount, minSpend);
        } else if (percentage > 0) {
            return String.format("%.0f%% off (Min spend: ₱%.2f)", percentage * 100, minSpend);
        } else {
            return String.format("₱%.2f off (Min spend: ₱%.2f)", flatAmount, minSpend);
        }
    }

    public String getCode() {
        return code;
    }

    public double getMinSpend() {
        return minSpend;
    }
}
