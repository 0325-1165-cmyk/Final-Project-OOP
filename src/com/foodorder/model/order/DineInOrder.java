package com.foodorder.model.order;

import com.foodorder.model.user.Customer;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `Order` abstract class.
 * 2. POLYMORPHISM:
 *    - Overrides `getOrderType()` returning `OrderType.DINE_IN`.
 *    - Overrides `calculateServiceFees()` applying a percentage-based table service fee.
 *    - Overrides `getFulfillmentDetails()`.
 * 3. ENCAPSULATION:
 *    - Private tableNumber and serviceChargeRate.
 * =========================================================================
 */
public class DineInOrder extends Order {

    private int tableNumber;
    private double serviceChargeRate; // e.g. 0.05 for 5% service charge

    public DineInOrder(String orderId, Customer customer, int tableNumber, double serviceChargeRate) {
        super(orderId, customer);
        setTableNumber(tableNumber);
        setServiceChargeRate(serviceChargeRate);
    }

    public DineInOrder(String orderId, Customer customer, int tableNumber) {
        this(orderId, customer, tableNumber, 0.05); // Default 5% service charge
    }

    @Override
    public OrderType getOrderType() {
        return OrderType.DINE_IN;
    }

    @Override
    public double calculateServiceFees() {
        return calculateNetSubtotal() * serviceChargeRate;
    }

    @Override
    public String getFulfillmentDetails() {
        return String.format("Table Number: #%d (Service Charge: %.1f%%)", tableNumber, serviceChargeRate * 100);
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Table number must be positive.");
        }
        this.tableNumber = tableNumber;
    }

    public double getServiceChargeRate() {
        return serviceChargeRate;
    }

    public void setServiceChargeRate(double serviceChargeRate) {
        if (serviceChargeRate < 0.0) {
            throw new IllegalArgumentException("Service charge rate cannot be negative.");
        }
        this.serviceChargeRate = serviceChargeRate;
    }
}
