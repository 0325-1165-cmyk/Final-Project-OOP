package com.foodorder.repository;

import java.util.List;
import java.util.Optional;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Generic data access interface hiding storage mechanics.
 *    - Allows services to query and persist entities through high-level contracts.
 * =========================================================================
 *
 * @param <T>  The entity type
 * @param <ID> The entity's primary key type
 */
public interface Repository<T, ID> {

    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean deleteById(ID id);

    boolean existsById(ID id);

    int count();
}
