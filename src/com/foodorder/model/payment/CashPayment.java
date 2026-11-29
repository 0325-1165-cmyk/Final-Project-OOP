package com.foodorder.model.payment;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `Payment` base class.
 * 2. POLYMORPHISM:
 *    - Overrides `processPayment()`: validates cash tendered vs amount due
 *      and automatically computes exact change.
 * 3. ENCAPSULATION:
 *    - Private attributes (cashTendered, changeAmount).
 * =========================================================================
 */
public class CashPayment extends Payment {

    private double cashTendered;
    private double changeAmount;

    public CashPayment(String paymentId, String orderId, double amountDue, double cashTendered) {
        super(paymentId, orderId, amountDue);
        setCashTendered(cashTendered);
        this.changeAmount = 0.0;
    }

    @Override
    public boolean processPayment() {
        if (cashTendered >= getAmountDue()) {
            this.changeAmount = cashTendered - getAmountDue();
            setStatus(PaymentStatus.SUCCESSFUL);
            return true;
        } else {
            setStatus(PaymentStatus.FAILED);
            return false;
        }
    }

    @Override
    public String getPaymentMethodName() {
        return "Cash on Hand";
    }

    @Override
    public String getPaymentReceiptDetails() {
        return String.format("Cash Tendered: ₱%.2f | Change Returned: ₱%.2f", cashTendered, changeAmount);
    }

    public double getCashTendered() {
        return cashTendered;
    }

    public void setCashTendered(double cashTendered) {
        if (cashTendered < 0.0) {
            throw new IllegalArgumentException("Cash tendered cannot be negative.");
        }
        this.cashTendered = cashTendered;
    }

    public double getChangeAmount() {
        return changeAmount;
    }
}
