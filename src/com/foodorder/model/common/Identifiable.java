package com.foodorder.model.common;

/**
 * Interface demonstrating Abstraction.
 * Enforces that implementing entities possess a unique identifier.
 *
 * @param <ID> Type of identifier (e.g. String, Long)
 */
public interface Identifiable<ID> {
    ID getId();
}
