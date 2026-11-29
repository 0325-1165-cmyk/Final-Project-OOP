package com.foodorder.model.common;

/**
 * Interface demonstrating Abstraction.
 * Enforces a standardized mechanism for formatting printable summaries and receipts.
 */
public interface Printable {
    /**
     * Formats object information into a clean, human-readable terminal display.
     *
     * @return Formatted multi-line text representation.
     */
    String toFormattedString();
}
