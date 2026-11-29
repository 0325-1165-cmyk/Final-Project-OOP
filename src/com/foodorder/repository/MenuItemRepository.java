package com.foodorder.repository;

import com.foodorder.model.menu.Category;
import com.foodorder.model.menu.MenuItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository specialized for menu items.
 * Demonstrates Inheritance by extending `InMemoryRepository`.
 */
public class MenuItemRepository extends InMemoryRepository<MenuItem, String> {

    public List<MenuItem> findByCategory(Category category) {
        List<MenuItem> results = new ArrayList<>();
        for (MenuItem item : storage.values()) {
            if (item.getCategory() == category) {
                results.add(item);
            }
        }
        return results;
    }

    public List<MenuItem> searchByName(String keyword) {
        List<MenuItem> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(storage.values());
        }
        String lowerKey = keyword.trim().toLowerCase();
        for (MenuItem item : storage.values()) {
            if (item.getName().toLowerCase().contains(lowerKey) ||
                item.getDescription().toLowerCase().contains(lowerKey)) {
                results.add(item);
            }
        }
        return results;
    }

    public List<MenuItem> findAvailable() {
        List<MenuItem> results = new ArrayList<>();
        for (MenuItem item : storage.values()) {
            if (item.isAvailable()) {
                results.add(item);
            }
        }
        return results;
    }
}
