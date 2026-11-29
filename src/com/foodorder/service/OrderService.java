package com.foodorder.service;

import com.foodorder.model.discount.Discount;
import com.foodorder.model.menu.MenuItem;
import com.foodorder.model.order.*;
import com.foodorder.model.user.Customer;
import com.foodorder.repository.MenuItemRepository;
import com.foodorder.repository.OrderRepository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. ABSTRACTION:
 *    - Coordinates all order creation, modification, stock integrity,
 *      and state machine transitions.
 * 2. POLYMORPHISM:
 *    - Instantiates specific subtypes (`DineInOrder`, `TakeOutOrder`, `DeliveryOrder`)
 *      and handles them uniformly via the abstract `Order` reference.
 * =========================================================================
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuRepository;
    private final AtomicInteger orderSequence = new AtomicInteger(1000);
    private com.foodorder.storage.FileDatabaseManager dbManager;

    public OrderService(OrderRepository orderRepository, MenuItemRepository menuRepository, com.foodorder.storage.FileDatabaseManager dbManager) {
        if (orderRepository == null || menuRepository == null) {
            throw new IllegalArgumentException("Repositories cannot be null.");
        }
        this.orderRepository = orderRepository;
        this.menuRepository = menuRepository;
        this.dbManager = dbManager;
        int maxId = 1000;
        for (Order o : orderRepository.findAll()) {
            if (o.getId() != null && o.getId().startsWith("ORD-")) {
                try {
                    int val = Integer.parseInt(o.getId().substring(4).trim());
                    if (val > maxId) maxId = val;
                } catch (Exception ignored) {}
            }
        }
        this.orderSequence.set(maxId);
    }

    public OrderService(OrderRepository orderRepository, MenuItemRepository menuRepository) {
        this(orderRepository, menuRepository, null);
    }

    private void syncDatabase() {
        if (dbManager != null) {
            dbManager.saveOrders(orderRepository.findAll());
            dbManager.saveMenuItems(menuRepository.findAll());
        }
    }

    public String generateNextOrderId() {
        return "ORD-" + orderSequence.incrementAndGet();
    }

    // -------------------------------------------------------------------------
    // Order Factory Methods (Polymorphic creation)
    // -------------------------------------------------------------------------

    public DineInOrder createDineInOrder(Customer customer, int tableNumber) {
        String id = generateNextOrderId();
        DineInOrder order = new DineInOrder(id, customer, tableNumber);
        orderRepository.save(order);
        syncDatabase();
        return order;
    }

    public TakeOutOrder createTakeOutOrder(Customer customer) {
        String id = generateNextOrderId();
        TakeOutOrder order = new TakeOutOrder(id, customer);
        orderRepository.save(order);
        syncDatabase();
        return order;
    }

    public DeliveryOrder createDeliveryOrder(Customer customer, String address, double distanceKm, String phone) {
        String id = generateNextOrderId();
        DeliveryOrder order = new DeliveryOrder(id, customer, address, distanceKm, phone);
        orderRepository.save(order);
        syncDatabase();
        return order;
    }

    // -------------------------------------------------------------------------
    // Item Cart Operations with Inventory Control (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public boolean addItemToOrder(String orderId, String menuItemId, int quantity, String instructions) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        Optional<MenuItem> itemOpt = menuRepository.findById(menuItemId);

        if (!orderOpt.isPresent() || !itemOpt.isPresent()) {
            return false;
        }

        Order order = orderOpt.get();
        MenuItem item = itemOpt.get();

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Items can only be added to PENDING orders.");
        }

        // Deduct inventory atomically
        if (item.reduceStock(quantity)) {
            order.addItem(item, quantity, instructions);
            orderRepository.save(order);
            menuRepository.save(item);
            syncDatabase();
            return true;
        } else {
            return false; // Insufficient inventory
        }
    }

    public boolean removeItemFromOrder(String orderId, String menuItemId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        Optional<MenuItem> itemOpt = menuRepository.findById(menuItemId);

        if (!orderOpt.isPresent() || !itemOpt.isPresent()) {
            return false;
        }

        Order order = orderOpt.get();
        MenuItem item = itemOpt.get();

        // Calculate how many were in the cart so we can refund to inventory
        int restoredCount = 0;
        for (OrderItem oi : order.getItems()) {
            if (oi.getItem().getId().equalsIgnoreCase(menuItemId)) {
                restoredCount += oi.getQuantity();
            }
        }

        if (restoredCount > 0 && order.removeItem(menuItemId)) {
            item.restock(restoredCount);
            orderRepository.save(order);
            menuRepository.save(item);
            syncDatabase();
            return true;
        }
        return false;
    }

    public void applyDiscount(String orderId, Discount discount) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setDiscount(discount);
            orderRepository.save(order);
            syncDatabase();
        }
    }

    public boolean updateOrderStatus(String orderId, OrderStatus newStatus) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.updateStatus(newStatus);
            orderRepository.save(order);
            syncDatabase();
            return true;
        }
        return false;
    }

    public boolean cancelOrder(String orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            // Restock all items
            for (OrderItem oi : order.getItems()) {
                Optional<MenuItem> itemOpt = menuRepository.findById(oi.getItem().getId());
                itemOpt.ifPresent(item -> {
                    item.restock(oi.getQuantity());
                    menuRepository.save(item);
                });
            }
            order.cancelOrder();
            orderRepository.save(order);
            syncDatabase();
            return true;
        }
        return false;
    }

    public Optional<Order> getOrderById(String orderId) {
        return orderRepository.findById(orderId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
}
