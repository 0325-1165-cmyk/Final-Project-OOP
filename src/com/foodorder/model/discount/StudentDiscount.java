package com.foodorder.model.discount;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. POLYMORPHISM:
 *    - Implements `Discount` interface.
 *    - Applies a 10% academic discount for enrolled students.
 * 2. ENCAPSULATION:
 *    - Encapsulates student identification and school details.
 * =========================================================================
 */
public class StudentDiscount implements Discount {

    private static final double RATE = 0.10; // 10% Discount
    private final String studentId;
    private final String schoolName;

    public StudentDiscount(String studentId, String schoolName) {
        this.studentId = (studentId != null) ? studentId.trim() : "STU-000";
        this.schoolName = (schoolName != null) ? schoolName.trim() : "LSPU";
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return Math.max(0.0, subtotal * RATE);
    }

    @Override
    public String getDiscountName() {
        return "Student Discount (10%)";
    }

    @Override
    public String getDiscountDescription() {
        return String.format("10%% off student perk | School: %s, ID: %s", schoolName, studentId);
    }

    public String getStudentId() {
        return studentId;
    }

    public String getSchoolName() {
        return schoolName;
    }
}
