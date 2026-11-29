package com.foodorder.model.discount;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Interface defining the behavioral contract for all discount strategies.
 *    - Allows the order system to compute deductions without hardcoding
 *      specific discount rules into the order class (Strategy Pattern).
 * =========================================================================
 */
public interface Discount {
    /**
     * Calculates the monetary reduction applied to the subtotal.
     *
     * @param subtotal The raw order subtotal.
     * @return Discount amount in Pesos (₱).
     */
    double calculateDiscount(double subtotal);

    /**
     * Returns the official name of the discount scheme.
     */
    String getDiscountName();

    /**
     * Returns a summary description of eligibility or calculation rule.
     */
    String getDiscountDescription();
}
