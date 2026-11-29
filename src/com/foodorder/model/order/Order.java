package com.foodorder.model.order;

import com.foodorder.model.common.Identifiable;
import com.foodorder.model.common.Payable;
import com.foodorder.model.common.Printable;
import com.foodorder.model.discount.Discount;
import com.foodorder.model.discount.NoDiscount;
import com.foodorder.model.menu.MenuItem;
import com.foodorder.model.user.Customer;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Abstract class defining complete order workflow and accounting contracts.
 *    - Implements `Identifiable<String>`, `Printable`, and `Payable`.
 *    - Declares abstract methods `getOrderType()`, `calculateServiceFees()`,
 *      and `getFulfillmentDetails()`.
 * 2. ENCAPSULATION:
 *    - Order items are protected inside private collection.
 *    - Items can only be added, modified, or removed via dedicated methods.
 *    - Protects state transitions of `OrderStatus`.
 * 3. POLYMORPHISM:
 *    - Overloaded `addItem()` methods (Compile-time Polymorphism).
 *    - Subclasses override fee calculations and fulfillment details (Runtime Polymorphism).
 *    - Dynamically delegates to polymorphic `Discount` and `MenuItem` strategies.
 * =========================================================================
 */
public abstract class Order implements Identifiable<String>, Printable, Payable {

    public static final double DEFAULT_VAT_RATE = 0.12; // 12% Value Added Tax (Philippines)

    private final String orderId;
    private final Customer customer;
    private final List<OrderItem> items;
    private OrderStatus status;
    private Discount discount;
    private final Date createdAt;
    private double vatRate;

    /**
     * Base constructor.
     */
    public Order(String orderId, Customer customer) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be blank.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Order must be associated with a Customer.");
        }
        this.orderId = orderId.trim().toUpperCase();
        this.customer = customer;
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.discount = new NoDiscount();
        this.createdAt = new Date();
        this.vatRate = DEFAULT_VAT_RATE;
    }

    // -------------------------------------------------------------------------
    // Abstract Methods (ABSTRACTION)
    // -------------------------------------------------------------------------

    /**
     * Returns the concrete order type enum (Dine-in, Take-out, Delivery).
     */
    public abstract OrderType getOrderType();

    /**
     * Calculates order-specific service charges or delivery fees.
     */
    public abstract double calculateServiceFees();

    /**
     * Returns fulfillment-specific details (e.g., Table #, Pickup time, Address).
     */
    public abstract String getFulfillmentDetails();

    // -------------------------------------------------------------------------
    // Compile-Time Polymorphism (Method Overloading)
    // -------------------------------------------------------------------------

    /**
     * Overloaded method: adds an item with quantity and special instructions.
     */
    public void addItem(MenuItem item, int quantity, String specialInstructions) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        // Check if item already exists with matching notes; combine quantities if so
        for (OrderItem orderItem : items) {
            if (orderItem.getItem().getId().equalsIgnoreCase(item.getId()) &&
                orderItem.getSpecialInstructions().equalsIgnoreCase(specialInstructions != null ? specialInstructions.trim() : "")) {
                orderItem.addQuantity(quantity);
                return;
            }
        }
        items.add(new OrderItem(item, quantity, specialInstructions));
    }

    /**
     * Overloaded method: adds an item with quantity only.
     */
    public void addItem(MenuItem item, int quantity) {
        addItem(item, quantity, "");
    }

    /**
     * Overloaded method: adds a single quantity of an item.
     */
    public void addItem(MenuItem item) {
        addItem(item, 1, "");
    }

    // -------------------------------------------------------------------------
    // Encapsulated Cart & Item Mutations
    // -------------------------------------------------------------------------

    public boolean removeItem(String menuItemId) {
        return items.removeIf(orderItem -> orderItem.getItem().getId().equalsIgnoreCase(menuItemId));
    }

    public boolean updateItemQuantity(String menuItemId, int newQuantity) {
        for (OrderItem oi : items) {
            if (oi.getItem().getId().equalsIgnoreCase(menuItemId)) {
                if (newQuantity <= 0) {
                    items.remove(oi);
                } else {
                    oi.setQuantity(newQuantity);
                }
                return true;
            }
        }
        return false;
    }

    public void clearItems() {
        items.clear();
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int getTotalItemCount() {
        int count = 0;
        for (OrderItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    // -------------------------------------------------------------------------
    // Financial Calculations (Runtime Polymorphism across items & discounts)
    // -------------------------------------------------------------------------

    /**
     * Sum of all line items before discounts or taxes.
     */
    public double calculateSubtotal() {
        double subtotal = 0.0;
        for (OrderItem oi : items) {
            subtotal += oi.getSubtotal(); // Polymorphic method call
        }
        return subtotal;
    }

    /**
     * Calculates the discount deduction based on the assigned discount strategy.
     */
    public double calculateDiscountAmount() {
        return discount.calculateDiscount(calculateSubtotal());
    }

    /**
     * Net subtotal after applying discount.
     */
    public double calculateNetSubtotal() {
        return Math.max(0.0, calculateSubtotal() - calculateDiscountAmount());
    }

    /**
     * Calculates Value Added Tax (12% standard Philippine VAT).
     */
    public double calculateVatAmount() {
        return calculateNetSubtotal() * vatRate;
    }

    /**
     * Final grand total due.
     * Grand Total = Net Subtotal + VAT + Service/Delivery Fees
     */
    @Override
    public double getPayableAmount() {
        return calculateNetSubtotal() + calculateVatAmount() + calculateServiceFees();
    }

    // -------------------------------------------------------------------------
    // Order State Transitions
    // -------------------------------------------------------------------------

    public void updateStatus(OrderStatus newStatus) {
        if (this.status == OrderStatus.COMPLETED && newStatus != OrderStatus.COMPLETED) {
            throw new IllegalStateException("Cannot change status of an already completed order.");
        }
        if (this.status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot change status of a cancelled order.");
        }
        this.status = newStatus;
    }

    public void cancelOrder() {
        if (this.status == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel an order that has already been completed.");
        }
        this.status = OrderStatus.CANCELLED;
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (ENCAPSULATION)
    // -------------------------------------------------------------------------

    @Override
    public String getId() {
        return orderId;
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Discount getDiscount() {
        return discount;
    }

    public void setDiscount(Discount discount) {
        this.discount = (discount != null) ? discount : new NoDiscount();
    }

    public Date getCreatedAt() {
        return new Date(createdAt.getTime());
    }

    public double getVatRate() {
        return vatRate;
    }

    public void setVatRate(double vatRate) {
        if (vatRate < 0.0) {
            throw new IllegalArgumentException("VAT rate cannot be negative.");
        }
        this.vatRate = vatRate;
    }

    // -------------------------------------------------------------------------
    // Printable Implementation
    // -------------------------------------------------------------------------

    @Override
    public String toFormattedString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("==============================================================\n"));
        sb.append(String.format("                 OFFICIAL ORDER INVOICE                       \n"));
        sb.append(String.format("==============================================================\n"));
        sb.append(String.format("Order ID    : %s\n", orderId));
        sb.append(String.format("Date / Time : %s\n", sdf.format(createdAt)));
        sb.append(String.format("Customer    : %s (%s)\n", customer.getName(), customer.getCustomerType().getDescription()));
        sb.append(String.format("Order Type  : %s\n", getOrderType().getLabel()));
        sb.append(String.format("Fulfillment : %s\n", getFulfillmentDetails()));
        sb.append(String.format("Status      : %s\n", status.getDisplay()));
        sb.append(String.format("--------------------------------------------------------------\n"));
        sb.append(String.format("%-26s %-6s %-12s %-10s\n", "Item Name", "Qty", "Unit Price", "Total"));
        sb.append(String.format("--------------------------------------------------------------\n"));

        for (OrderItem oi : items) {
            sb.append(String.format("%-26s %-6d ₱%-11.2f ₱%-10.2f\n",
                    truncate(oi.getItem().getName(), 25),
                    oi.getQuantity(),
                    oi.getItem().calculatePrice(),
                    oi.getSubtotal()));
            if (!oi.getSpecialInstructions().isEmpty()) {
                sb.append(String.format("  ↳ Note: %s\n", oi.getSpecialInstructions()));
            }
        }

        sb.append(String.format("--------------------------------------------------------------\n"));
        sb.append(String.format("%-45s: ₱%10.2f\n", "Gross Subtotal", calculateSubtotal()));
        if (calculateDiscountAmount() > 0) {
            sb.append(String.format("%-45s: -₱%9.2f (%s)\n", "Discount", calculateDiscountAmount(), discount.getDiscountName()));
        }
        sb.append(String.format("%-45s: ₱%10.2f\n", "Net Taxable Amount", calculateNetSubtotal()));
        sb.append(String.format("%-45s: ₱%10.2f\n", String.format("VAT (%.0f%%)", vatRate * 100), calculateVatAmount()));
        if (calculateServiceFees() > 0) {
            sb.append(String.format("%-45s: ₱%10.2f\n", "Service/Fulfillment Fee", calculateServiceFees()));
        }
        sb.append(String.format("==============================================================\n"));
        sb.append(String.format("%-45s: ₱%10.2f\n", "GRAND TOTAL DUE", getPayableAmount()));
        sb.append(String.format("==============================================================\n"));
        return sb.toString();
    }

    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
