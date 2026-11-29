package com.foodorder.repository;

import com.foodorder.model.common.Identifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION & INHERITANCE:
 *    - Generic abstract class implementing the `Repository` interface.
 *    - Reused by all concrete repository classes.
 * 2. ENCAPSULATION:
 *    - In-memory Map is protected; all access happens through safe methods.
 *    - Returns defensive copies of lists (`Collections.unmodifiableList`).
 * =========================================================================
 */
public abstract class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {

    protected final Map<ID, T> storage = new ConcurrentHashMap<>();

    @Override
    public void save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity to save cannot be null.");
        }
        storage.put(entity.getId(), entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }

    @Override
    public boolean deleteById(ID id) {
        if (id == null) {
            return false;
        }
        return storage.remove(id) != null;
    }

    @Override
    public boolean existsById(ID id) {
        if (id == null) {
            return false;
        }
        return storage.containsKey(id);
    }

    @Override
    public int count() {
        return storage.size();
    }
}
