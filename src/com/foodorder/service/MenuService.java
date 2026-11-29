package com.foodorder.service;

import com.foodorder.model.menu.Category;
import com.foodorder.model.menu.MenuItem;
import com.foodorder.repository.MenuItemRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Encapsulates high-level menu management workflows.
 * 2. POLYMORPHISM (Method Overloading):
 *    - Multiple overloaded variations of `searchItems(...)` demonstrating
 *      compile-time polymorphism.
 * =========================================================================
 */
public class MenuService {

    private final MenuItemRepository menuRepository;
    private com.foodorder.storage.FileDatabaseManager dbManager;

    public MenuService(MenuItemRepository menuRepository, com.foodorder.storage.FileDatabaseManager dbManager) {
        if (menuRepository == null) {
            throw new IllegalArgumentException("Menu repository cannot be null.");
        }
        this.menuRepository = menuRepository;
        this.dbManager = dbManager;
    }

    public MenuService(MenuItemRepository menuRepository) {
        this(menuRepository, null);
    }

    private void syncDatabase() {
        if (dbManager != null) {
            dbManager.saveMenuItems(menuRepository.findAll());
        }
    }

    public List<MenuItem> getAllMenuItems() {
        return menuRepository.findAll();
    }

    public List<MenuItem> getAvailableMenuItems() {
        return menuRepository.findAvailable();
    }

    public Optional<MenuItem> getItemById(String id) {
        return menuRepository.findById(id);
    }

    public void addMenuItem(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Menu item cannot be null.");
        }
        if (menuRepository.existsById(item.getId())) {
            throw new IllegalArgumentException("Item with ID " + item.getId() + " already exists.");
        }
        menuRepository.save(item);
        syncDatabase();
    }

    public boolean updatePrice(String itemId, double newPrice) {
        Optional<MenuItem> opt = menuRepository.findById(itemId);
        if (opt.isPresent()) {
            MenuItem item = opt.get();
            item.setBasePrice(newPrice);
            menuRepository.save(item);
            syncDatabase();
            return true;
        }
        return false;
    }

    public boolean restockItem(String itemId, int additionalUnits) {
        Optional<MenuItem> opt = menuRepository.findById(itemId);
        if (opt.isPresent()) {
            MenuItem item = opt.get();
            item.restock(additionalUnits);
            menuRepository.save(item);
            syncDatabase();
            return true;
        }
        return false;
    }

    public boolean removeMenuItem(String itemId) {
        boolean removed = menuRepository.deleteById(itemId);
        if (removed) {
            syncDatabase();
        }
        return removed;
    }

    // -------------------------------------------------------------------------
    // Method Overloading (Compile-Time Polymorphism)
    // -------------------------------------------------------------------------

    /**
     * Search overload 1: Search by text keyword.
     */
    public List<MenuItem> searchItems(String keyword) {
        return menuRepository.searchByName(keyword);
    }

    /**
     * Search overload 2: Search by specific category.
     */
    public List<MenuItem> searchItems(Category category) {
        return menuRepository.findByCategory(category);
    }

    /**
     * Search overload 3: Search within a price range.
     */
    public List<MenuItem> searchItems(double minPrice, double maxPrice) {
        List<MenuItem> matched = new ArrayList<>();
        for (MenuItem item : menuRepository.findAll()) {
            double price = item.calculatePrice();
            if (price >= minPrice && price <= maxPrice) {
                matched.add(item);
            }
        }
        return matched;
    }

    /**
     * Search overload 4: Search by category AND maximum price limit.
     */
    public List<MenuItem> searchItems(Category category, double maxPrice) {
        List<MenuItem> matched = new ArrayList<>();
        for (MenuItem item : menuRepository.findByCategory(category)) {
            if (item.calculatePrice() <= maxPrice) {
                matched.add(item);
            }
        }
        return matched;
    }
}
