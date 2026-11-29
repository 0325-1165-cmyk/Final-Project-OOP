package com.foodorder.model.user;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `User` base class.
 * 2. ENCAPSULATION:
 *    - Encapsulates admin security PIN and employee credentials.
 *    - Direct pin check method encapsulates credential verification.
 * 3. POLYMORPHISM:
 *    - Overrides permissions to grant system management operations.
 * =========================================================================
 */
public class Admin extends User {

    private String employeeId;
    private String department;
    private String securityPin;

    public Admin(String id, String name, String email, String username, String password,
                 String employeeId, String department, String securityPin) {
        super(id, name, email, username, password);
        this.employeeId = (employeeId != null) ? employeeId.trim() : "EMP-001";
        this.department = (department != null) ? department.trim() : "Management";
        this.securityPin = (securityPin != null) ? securityPin.trim() : "1234";
    }

    public Admin(String id, String name, String email, String employeeId, String department, String securityPin) {
        this(id, name, email, email != null ? email.split("@")[0] : id, "admin123", employeeId, department, securityPin);
    }

    /**
     * Encapsulated authentication helper.
     */
    public boolean verifyPin(String pin) {
        return this.securityPin.equals(pin != null ? pin.trim() : "");
    }

    // -------------------------------------------------------------------------
    // Polymorphic Implementations
    // -------------------------------------------------------------------------

    @Override
    public String getRoleDescription() {
        return "System Administrator (" + department + ")";
    }

    @Override
    public boolean hasAdminPrivileges() {
        return true;
    }

    @Override
    public String toFormattedString() {
        return String.format("%s | EmpID: %-8s | Dept: %s",
                super.toFormattedString(), employeeId, department);
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setSecurityPin(String securityPin) {
        if (securityPin == null || securityPin.length() < 4) {
            throw new IllegalArgumentException("PIN must be at least 4 digits.");
        }
        this.securityPin = securityPin.trim();
    }
}
