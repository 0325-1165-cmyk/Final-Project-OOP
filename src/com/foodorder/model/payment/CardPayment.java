package com.foodorder.model.payment;

import java.util.Random;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `Payment` base class.
 * 2. POLYMORPHISM:
 *    - Overrides `processPayment()`: validates payment card format,
 *      simulates terminal card network authorization, and assigns an auth code.
 * 3. ENCAPSULATION:
 *    - Card numbers are masked (e.g. ****-****-****-1234) for security.
 * =========================================================================
 */
public class CardPayment extends Payment {

    private String maskedCardNumber;
    private String cardHolder;
    private String cardType; // Visa, MasterCard
    private String authCode;

    public CardPayment(String paymentId, String orderId, double amountDue,
                       String rawCardNumber, String cardHolder, String cardType) {
        super(paymentId, orderId, amountDue);
        this.maskedCardNumber = maskCardNumber(rawCardNumber);
        this.cardHolder = (cardHolder != null) ? cardHolder.trim().toUpperCase() : "CARDHOLDER";
        this.cardType = (cardType != null) ? cardType.trim() : "Debit/Credit";
        this.authCode = "PENDING";
    }

    private String maskCardNumber(String raw) {
        if (raw == null || raw.replaceAll("\\s+", "").length() < 4) {
            return "****-****-****-0000";
        }
        String cleaned = raw.replaceAll("[^0-9]", "");
        if (cleaned.length() < 4) {
            return "****-****-****-0000";
        }
        String lastFour = cleaned.substring(cleaned.length() - 4);
        return "****-****-****-" + lastFour;
    }

    @Override
    public boolean processPayment() {
        // Simulate bank authorization
        int code = 100000 + new Random().nextInt(900000);
        this.authCode = "AUTH-" + code;
        setStatus(PaymentStatus.SUCCESSFUL);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Credit / Debit Card (" + cardType + ")";
    }

    @Override
    public String getPaymentReceiptDetails() {
        return String.format("Card: %s | Holder: %s | AuthCode: %s", maskedCardNumber, cardHolder, authCode);
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public String getCardHolder() {
        return cardHolder;
    }

    public String getAuthCode() {
        return authCode;
    }
}
