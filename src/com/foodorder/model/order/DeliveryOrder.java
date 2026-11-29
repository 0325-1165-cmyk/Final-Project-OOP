package com.foodorder.model.order;

import com.foodorder.model.user.Customer;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `Order` abstract class.
 * 2. POLYMORPHISM:
 *    - Overrides `getOrderType()` returning `OrderType.DELIVERY`.
 *    - Overrides `calculateServiceFees()`: dynamic calculation combining base
 *      courier booking fee + distance-based kilometer rate.
 *    - Overrides `getFulfillmentDetails()`.
 * 3. ENCAPSULATION:
 *    - Validates delivery address, distance, and rider contact number.
 * =========================================================================
 */
public class DeliveryOrder extends Order {

    private String deliveryAddress;
    private double distanceKm;
    private double baseDeliveryFee;
    private double perKmFee;
    private String recipientPhone;

    public DeliveryOrder(String orderId, Customer customer, String deliveryAddress,
                         double distanceKm, double baseDeliveryFee, double perKmFee, String recipientPhone) {
        super(orderId, customer);
        setDeliveryAddress(deliveryAddress);
        setDistanceKm(distanceKm);
        setBaseDeliveryFee(baseDeliveryFee);
        setPerKmFee(perKmFee);
        setRecipientPhone(recipientPhone);
    }

    public DeliveryOrder(String orderId, Customer customer, String deliveryAddress, double distanceKm, String recipientPhone) {
        this(orderId, customer, deliveryAddress, distanceKm, 49.00, 10.00, recipientPhone);
    }

    @Override
    public OrderType getOrderType() {
        return OrderType.DELIVERY;
    }

    @Override
    public double calculateServiceFees() {
        return baseDeliveryFee + (distanceKm * perKmFee);
    }

    @Override
    public String getFulfillmentDetails() {
        return String.format("Delivery Address: %s (%.1f km) | Phone: %s | Courier Fee: ₱%.2f",
                deliveryAddress, distanceKm, recipientPhone, calculateServiceFees());
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery address cannot be empty.");
        }
        this.deliveryAddress = deliveryAddress.trim();
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        if (distanceKm < 0.0) {
            throw new IllegalArgumentException("Distance cannot be negative.");
        }
        this.distanceKm = distanceKm;
    }

    public double getBaseDeliveryFee() {
        return baseDeliveryFee;
    }

    public void setBaseDeliveryFee(double baseDeliveryFee) {
        if (baseDeliveryFee < 0.0) {
            throw new IllegalArgumentException("Base delivery fee cannot be negative.");
        }
        this.baseDeliveryFee = baseDeliveryFee;
    }

    public double getPerKmFee() {
        return perKmFee;
    }

    public void setPerKmFee(double perKmFee) {
        if (perKmFee < 0.0) {
            throw new IllegalArgumentException("Per km fee cannot be negative.");
        }
        this.perKmFee = perKmFee;
    }

    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = (recipientPhone != null) ? recipientPhone.trim() : "N/A";
    }
}
