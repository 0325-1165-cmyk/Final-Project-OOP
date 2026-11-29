package com.foodorder.model.user;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `User` base class.
 * 2. ENCAPSULATION:
 *    - Private attributes (contactNumber, customerType, loyaltyPoints).
 *    - Business logic validation for redeeming loyalty points.
 * 3. POLYMORPHISM:
 *    - Overrides role descriptions and permissions for customer behavior.
 * =========================================================================
 */
public class Customer extends User {

    private String contactNumber;
    private CustomerType customerType;
    private int loyaltyPoints;

    /**
     * Fully-parameterized constructor including credentials.
     */
    public Customer(String id, String name, String email, String username, String password,
                    String contactNumber, CustomerType customerType, int loyaltyPoints) {
        super(id, name, email, username, password);
        setContactNumber(contactNumber);
        setCustomerType(customerType);
        setLoyaltyPoints(loyaltyPoints);
    }

    /**
     * Parameterized constructor with default credentials.
     */
    public Customer(String id, String name, String email, String contactNumber,
                    CustomerType customerType, int loyaltyPoints) {
        this(id, name, email, email != null ? email.split("@")[0] : id, "user123",
                contactNumber, customerType, loyaltyPoints);
    }

    /**
     * Overloaded constructor for new regular customer with default password.
     * Demonstrates Compile-Time Polymorphism.
     */
    public Customer(String id, String name, String email, String contactNumber) {
        this(id, name, email, contactNumber, CustomerType.REGULAR, 0);
    }

    // -------------------------------------------------------------------------
    // Loyalty Points Business Logic (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public void addLoyaltyPoints(int points) {
        if (points > 0) {
            this.loyaltyPoints += points;
        }
    }

    public boolean redeemLoyaltyPoints(int points) {
        if (points > 0 && this.loyaltyPoints >= points) {
            this.loyaltyPoints -= points;
            return true;
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Polymorphic Implementations
    // -------------------------------------------------------------------------

    @Override
    public String getRoleDescription() {
        return "Customer (" + customerType.getDescription() + ")";
    }

    @Override
    public boolean hasAdminPrivileges() {
        return false;
    }

    @Override
    public String toFormattedString() {
        return String.format("%s | Phone: %-12s | Points: %d pts",
                super.toFormattedString(), contactNumber, loyaltyPoints);
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = (contactNumber != null) ? contactNumber.trim() : "N/A";
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = (customerType != null) ? customerType : CustomerType.REGULAR;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        if (loyaltyPoints < 0) {
            throw new IllegalArgumentException("Loyalty points cannot be negative.");
        }
        this.loyaltyPoints = loyaltyPoints;
    }
}
