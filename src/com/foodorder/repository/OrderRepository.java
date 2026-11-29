package com.foodorder.repository;

import com.foodorder.model.order.Order;
import com.foodorder.model.order.OrderStatus;
import com.foodorder.model.order.OrderType;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository specialized for order records.
 * Demonstrates Inheritance by extending `InMemoryRepository`.
 */
public class OrderRepository extends InMemoryRepository<Order, String> {

    public List<Order> findByCustomerId(String customerId) {
        List<Order> list = new ArrayList<>();
        if (customerId == null) return list;
        for (Order o : storage.values()) {
            if (o.getCustomer().getId().equalsIgnoreCase(customerId)) {
                list.add(o);
            }
        }
        return list;
    }

    public List<Order> findByStatus(OrderStatus status) {
        List<Order> list = new ArrayList<>();
        for (Order o : storage.values()) {
            if (o.getStatus() == status) {
                list.add(o);
            }
        }
        return list;
    }

    public List<Order> findByType(OrderType type) {
        List<Order> list = new ArrayList<>();
        for (Order o : storage.values()) {
            if (o.getOrderType() == type) {
                list.add(o);
            }
        }
        return list;
    }
}
