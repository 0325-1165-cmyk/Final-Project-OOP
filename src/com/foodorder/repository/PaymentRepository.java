package com.foodorder.repository;

import com.foodorder.model.payment.Payment;
import com.foodorder.model.payment.PaymentStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository specialized for payment records.
 * Demonstrates Inheritance by extending `InMemoryRepository`.
 */
public class PaymentRepository extends InMemoryRepository<Payment, String> {

    public Optional<Payment> findByOrderId(String orderId) {
        if (orderId == null) return Optional.empty();
        for (Payment p : storage.values()) {
            if (p.getOrderId().equalsIgnoreCase(orderId)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    public List<Payment> findSuccessfulPayments() {
        List<Payment> list = new ArrayList<>();
        for (Payment p : storage.values()) {
            if (p.getStatus() == PaymentStatus.SUCCESSFUL) {
                list.add(p);
            }
        }
        return list;
    }

    public double calculateTotalRevenue() {
        double revenue = 0.0;
        for (Payment p : storage.values()) {
            if (p.getStatus() == PaymentStatus.SUCCESSFUL) {
                revenue += p.getAmountDue();
            }
        }
        return revenue;
    }
}
