package com.foodorder.model.discount;

/**
 * =========================================================================
 * Null-Object implementation of `Discount`.
 * Prevents null reference checks and adheres cleanly to Polymorphism.
 * =========================================================================
 */
public class NoDiscount implements Discount {

    @Override
    public double calculateDiscount(double subtotal) {
        return 0.0;
    }

    @Override
    public String getDiscountName() {
        return "None";
    }

    @Override
    public String getDiscountDescription() {
        return "Standard pricing without promotional discount.";
    }
}
