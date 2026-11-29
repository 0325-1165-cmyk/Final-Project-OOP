package com.foodorder.model.order;

import com.foodorder.model.user.Customer;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `Order` abstract class.
 * 2. POLYMORPHISM:
 *    - Overrides `getOrderType()` returning `OrderType.TAKE_OUT`.
 *    - Overrides `calculateServiceFees()` calculating packaging materials fee.
 *    - Overrides `getFulfillmentDetails()`.
 * 3. ENCAPSULATION:
 *    - Private packaging fee and pickup wait time attributes.
 * =========================================================================
 */
public class TakeOutOrder extends Order {

    private double packagingFee;
    private int estimatedPickupMinutes;

    public TakeOutOrder(String orderId, Customer customer, double packagingFee, int estimatedPickupMinutes) {
        super(orderId, customer);
        setPackagingFee(packagingFee);
        setEstimatedPickupMinutes(estimatedPickupMinutes);
    }

    public TakeOutOrder(String orderId, Customer customer) {
        this(orderId, customer, 25.00, 20); // Default ₱25 eco-packaging, 20 mins prep
    }

    @Override
    public OrderType getOrderType() {
        return OrderType.TAKE_OUT;
    }

    @Override
    public double calculateServiceFees() {
        return packagingFee;
    }

    @Override
    public String getFulfillmentDetails() {
        return String.format("Takeaway Counter (Eco-Box Fee: ₱%.2f, Ready in ~%d mins)",
                packagingFee, estimatedPickupMinutes);
    }

    public double getPackagingFee() {
        return packagingFee;
    }

    public void setPackagingFee(double packagingFee) {
        if (packagingFee < 0.0) {
            throw new IllegalArgumentException("Packaging fee cannot be negative.");
        }
        this.packagingFee = packagingFee;
    }

    public int getEstimatedPickupMinutes() {
        return estimatedPickupMinutes;
    }

    public void setEstimatedPickupMinutes(int estimatedPickupMinutes) {
        if (estimatedPickupMinutes <= 0) {
            throw new IllegalArgumentException("Pickup minutes must be positive.");
        }
        this.estimatedPickupMinutes = estimatedPickupMinutes;
    }
}
