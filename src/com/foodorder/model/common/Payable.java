package com.foodorder.model.common;

/**
 * Interface demonstrating Abstraction.
 * Enforces calculation of financial liabilities for billable entities.
 */
public interface Payable {
    /**
     * Calculates the total payable amount after adjustments.
     *
     * @return Final monetary amount due.
     */
    double getPayableAmount();
}
