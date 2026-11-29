package com.foodorder.model.payment;

import com.foodorder.model.common.Identifiable;
import com.foodorder.model.common.Printable;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Abstract class defining the transaction model for all payment processors.
 *    - Declares abstract methods `processPayment()`, `getPaymentMethodName()`,
 *      and `getPaymentReceiptDetails()`.
 *    - Implements `Identifiable<String>` and `Printable`.
 * 2. ENCAPSULATION:
 *    - Protects transaction state, monetary amounts, and payment timestamp.
 * =========================================================================
 */
public abstract class Payment implements Identifiable<String>, Printable {

    private final String paymentId;
    private final String orderId;
    private final double amountDue;
    private final Date transactionDate;
    private PaymentStatus status;

    public Payment(String paymentId, String orderId, double amountDue) {
        if (paymentId == null || paymentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment ID cannot be blank.");
        }
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be blank.");
        }
        if (amountDue < 0.0) {
            throw new IllegalArgumentException("Amount due cannot be negative.");
        }
        this.paymentId = paymentId.trim().toUpperCase();
        this.orderId = orderId.trim().toUpperCase();
        this.amountDue = amountDue;
        this.transactionDate = new Date();
        this.status = PaymentStatus.PENDING;
    }

    // -------------------------------------------------------------------------
    // Abstract Methods (ABSTRACTION)
    // -------------------------------------------------------------------------

    /**
     * Executes the concrete payment gateway logic.
     *
     * @return true if transaction is approved, false otherwise.
     */
    public abstract boolean processPayment();

    /**
     * Returns the name of the payment mode (Cash, Card, E-Wallet).
     */
    public abstract String getPaymentMethodName();

    /**
     * Returns detailed receipt information specific to this method.
     */
    public abstract String getPaymentReceiptDetails();

    // -------------------------------------------------------------------------
    // Getters and Setters (ENCAPSULATION)
    // -------------------------------------------------------------------------

    @Override
    public String getId() {
        return paymentId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getOrderId() {
        return orderId;
    }

    public double getAmountDue() {
        return amountDue;
    }

    public Date getTransactionDate() {
        return new Date(transactionDate.getTime());
    }

    public PaymentStatus getStatus() {
        return status;
    }

    protected void setStatus(PaymentStatus status) {
        this.status = status;
    }

    @Override
    public String toFormattedString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("--------------------------------------------------------------\n");
        sb.append(String.format("Payment ID     : %s\n", paymentId));
        sb.append(String.format("Order Ref      : %s\n", orderId));
        sb.append(String.format("Payment Method : %s\n", getPaymentMethodName()));
        sb.append(String.format("Timestamp      : %s\n", sdf.format(transactionDate)));
        sb.append(String.format("Amount Due     : ₱%.2f\n", amountDue));
        sb.append(String.format("Details        : %s\n", getPaymentReceiptDetails()));
        sb.append(String.format("Payment Status : %s\n", status.getDisplay()));
        sb.append("--------------------------------------------------------------\n");
        return sb.toString();
    }
}
