package com.foodorder.model.discount;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. POLYMORPHISM:
 *    - Implements `Discount` interface.
 *    - Computes 20% statutory discount in compliance with RA 9994 (Senior/PWD).
 * 2. ENCAPSULATION:
 *    - Encapsulates government ID number and beneficiary name.
 * =========================================================================
 */
public class SeniorCitizenDiscount implements Discount {

    private static final double RATE = 0.20; // 20% Discount
    private final String seniorPwdId;
    private final String holderName;

    public SeniorCitizenDiscount(String seniorPwdId, String holderName) {
        this.seniorPwdId = (seniorPwdId != null) ? seniorPwdId.trim() : "SENIOR-ID-000";
        this.holderName = (holderName != null) ? holderName.trim() : "Valued Senior/PWD";
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return Math.max(0.0, subtotal * RATE);
    }

    @Override
    public String getDiscountName() {
        return "Senior Citizen / PWD Discount (20%)";
    }

    @Override
    public String getDiscountDescription() {
        return String.format("20%% off under RA 9994 | ID: %s (%s)", seniorPwdId, holderName);
    }

    public String getSeniorPwdId() {
        return seniorPwdId;
    }

    public String getHolderName() {
        return holderName;
    }
}
