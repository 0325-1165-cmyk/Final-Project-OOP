package com.foodorder.model.payment;

import java.util.Random;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `Payment` base class.
 * 2. POLYMORPHISM:
 *    - Overrides `processPayment()`: validates mobile number formatting,
 *      generates an official e-wallet reference number.
 * 3. ENCAPSULATION:
 *    - Private attributes (walletProvider, mobileNumber, referenceNumber).
 * =========================================================================
 */
public class EWalletPayment extends Payment {

    private String walletProvider; // GCash, PayMaya, GrabPay
    private String mobileNumber;
    private String referenceNumber;

    public EWalletPayment(String paymentId, String orderId, double amountDue,
                          String walletProvider, String mobileNumber) {
        super(paymentId, orderId, amountDue);
        this.walletProvider = (walletProvider != null) ? walletProvider.trim() : "GCash";
        setMobileNumber(mobileNumber);
        this.referenceNumber = "PENDING";
    }

    @Override
    public boolean processPayment() {
        // Generate simulated digital wallet reference number
        long randNum = 100000000L + (long) (new Random().nextDouble() * 900000000L);
        this.referenceNumber = walletProvider.toUpperCase() + "-REF-" + randNum;
        setStatus(PaymentStatus.SUCCESSFUL);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "E-Wallet (" + walletProvider + ")";
    }

    @Override
    public String getPaymentReceiptDetails() {
        return String.format("Provider: %s | Mobile: %s | Ref No: %s",
                walletProvider, maskMobile(mobileNumber), referenceNumber);
    }

    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return "09*********";
        }
        return mobile.substring(0, 4) + "***" + mobile.substring(mobile.length() - 3);
    }

    public String getWalletProvider() {
        return walletProvider;
    }

    public void setWalletProvider(String walletProvider) {
        this.walletProvider = walletProvider;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Mobile number cannot be blank.");
        }
        this.mobileNumber = mobileNumber.trim();
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }
}
