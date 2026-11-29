package com.foodorder.service;

import com.foodorder.model.order.Order;
import com.foodorder.model.order.OrderStatus;
import com.foodorder.model.payment.*;
import com.foodorder.model.user.Customer;
import com.foodorder.repository.OrderRepository;
import com.foodorder.repository.PaymentRepository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Shields checkout clients from payment processor differences.
 * 2. POLYMORPHISM (Method Overloading & Overriding):
 *    - Overloaded methods for Cash, Card, and E-Wallet processing.
 *    - Polymorphic execution of `payment.processPayment()` on abstract `Payment`.
 * 3. ENCAPSULATION:
 *    - Ensures financial accounting integrity, transitions order state,
 *      and awards customer loyalty points upon payment success.
 * =========================================================================
 */
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final AtomicInteger paymentSequence = new AtomicInteger(5000);
    private com.foodorder.storage.FileDatabaseManager dbManager;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository, com.foodorder.storage.FileDatabaseManager dbManager) {
        if (paymentRepository == null || orderRepository == null) {
            throw new IllegalArgumentException("Repositories cannot be null.");
        }
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.dbManager = dbManager;
        int maxId = 5000;
        for (Payment p : paymentRepository.findAll()) {
            if (p.getId() != null && p.getId().startsWith("PAY-")) {
                try {
                    int val = Integer.parseInt(p.getId().substring(4).trim());
                    if (val > maxId) maxId = val;
                } catch (Exception ignored) {}
            }
        }
        this.paymentSequence.set(maxId);
    }

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this(paymentRepository, orderRepository, null);
    }

    public String generateNextPaymentId() {
        return "PAY-" + paymentSequence.incrementAndGet();
    }

    // -------------------------------------------------------------------------
    // Method Overloading (Compile-Time Polymorphism)
    // -------------------------------------------------------------------------

    /**
     * Overload 1: Processes Cash payment.
     */
    public CashPayment processCashPayment(Order order, double cashTendered) {
        String pid = generateNextPaymentId();
        CashPayment payment = new CashPayment(pid, order.getId(), order.getPayableAmount(), cashTendered);
        executePaymentTransaction(payment, order);
        return payment;
    }

    /**
     * Overload 2: Processes Credit/Debit Card payment.
     */
    public CardPayment processCardPayment(Order order, String cardNumber, String cardHolder, String cardType) {
        String pid = generateNextPaymentId();
        CardPayment payment = new CardPayment(pid, order.getId(), order.getPayableAmount(), cardNumber, cardHolder, cardType);
        executePaymentTransaction(payment, order);
        return payment;
    }

    /**
     * Overload 3: Processes E-Wallet payment (GCash, Maya, GrabPay).
     */
    public EWalletPayment processEWalletPayment(Order order, String walletProvider, String mobileNumber) {
        String pid = generateNextPaymentId();
        EWalletPayment payment = new EWalletPayment(pid, order.getId(), order.getPayableAmount(), walletProvider, mobileNumber);
        executePaymentTransaction(payment, order);
        return payment;
    }

    // -------------------------------------------------------------------------
    // Runtime Polymorphic Dispatch
    // -------------------------------------------------------------------------

    /**
     * Executes the polymorphic payment contract uniformly regardless of payment type.
     */
    public boolean executePaymentTransaction(Payment payment, Order order) {
        // Dynamic dispatch: calls CashPayment, CardPayment, or EWalletPayment implementation!
        boolean success = payment.processPayment();

        paymentRepository.save(payment);

        if (success) {
            // Update order status to PREPARING
            order.updateStatus(OrderStatus.PREPARING);
            orderRepository.save(order);

            // Award customer loyalty points (1 point per ₱100 spent)
            Customer customer = order.getCustomer();
            int pointsEarned = (int) (order.getPayableAmount() / 100.0);
            if (pointsEarned > 0) {
                customer.addLoyaltyPoints(pointsEarned);
            }
        }

        if (dbManager != null) {
            dbManager.savePayments(paymentRepository.findAll());
            dbManager.saveOrders(orderRepository.findAll());
        }
        return success;
    }

    public Optional<Payment> getPaymentForOrder(String orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public double getTotalRevenue() {
        return paymentRepository.calculateTotalRevenue();
    }
}
