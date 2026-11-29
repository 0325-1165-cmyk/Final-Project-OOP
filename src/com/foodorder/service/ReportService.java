package com.foodorder.service;

import com.foodorder.model.order.Order;
import com.foodorder.model.order.OrderItem;
import com.foodorder.model.order.OrderStatus;
import com.foodorder.model.order.OrderType;
import com.foodorder.model.payment.Payment;
import com.foodorder.model.payment.PaymentStatus;
import com.foodorder.repository.OrderRepository;
import com.foodorder.repository.PaymentRepository;

import java.util.*;

/**
 * =========================================================================
 * Service providing managerial analytics and business intelligence reports.
 * Demonstrates Abstraction by synthesizing raw domain entities into summaries.
 * =========================================================================
 */
public class ReportService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public ReportService(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    public static class SalesAnalytics {
        public int totalOrders;
        public int completedOrders;
        public int cancelledOrders;
        public int pendingOrders;
        public double totalRevenue;
        public double averageOrderValue;
        public Map<OrderType, Double> revenueByOrderType = new EnumMap<>(OrderType.class);
        public Map<String, Integer> itemSalesCount = new HashMap<>();
    }

    public SalesAnalytics compileAnalytics() {
        SalesAnalytics data = new SalesAnalytics();
        List<Order> orders = orderRepository.findAll();
        List<Payment> payments = paymentRepository.findSuccessfulPayments();

        data.totalOrders = orders.size();

        for (Order o : orders) {
            if (o.getStatus() == OrderStatus.COMPLETED) {
                data.completedOrders++;
            } else if (o.getStatus() == OrderStatus.CANCELLED) {
                data.cancelledOrders++;
            } else {
                data.pendingOrders++;
            }

            // Tally items sold
            for (OrderItem item : o.getItems()) {
                String itemName = item.getItem().getName();
                data.itemSalesCount.put(itemName,
                        data.itemSalesCount.getOrDefault(itemName, 0) + item.getQuantity());
            }

            // Tally revenue by order type
            double orderTotal = o.getPayableAmount();
            data.revenueByOrderType.put(o.getOrderType(),
                    data.revenueByOrderType.getOrDefault(o.getOrderType(), 0.0) + orderTotal);
        }

        data.totalRevenue = paymentRepository.calculateTotalRevenue();
        data.averageOrderValue = (payments.isEmpty()) ? 0.0 : (data.totalRevenue / payments.size());

        return data;
    }

    public String generateFormattedSummaryReport() {
        SalesAnalytics a = compileAnalytics();
        StringBuilder sb = new StringBuilder();
        sb.append("==============================================================\n");
        sb.append("           RESTAURANT MANAGEMENT & SALES ANALYTICS            \n");
        sb.append("==============================================================\n");
        sb.append(String.format("Total Orders Logged    : %d\n", a.totalOrders));
        sb.append(String.format(" - Completed & Served  : %d\n", a.completedOrders));
        sb.append(String.format(" - Active / In Process : %d\n", a.pendingOrders));
        sb.append(String.format(" - Cancelled           : %d\n", a.cancelledOrders));
        sb.append("--------------------------------------------------------------\n");
        sb.append(String.format("Total Realized Revenue : ₱%,12.2f\n", a.totalRevenue));
        sb.append(String.format("Average Order Value    : ₱%,12.2f\n", a.averageOrderValue));
        sb.append("--------------------------------------------------------------\n");
        sb.append("Revenue by Order Channel:\n");
        for (OrderType type : OrderType.values()) {
            double rev = a.revenueByOrderType.getOrDefault(type, 0.0);
            sb.append(String.format("  • %-12s : ₱%,10.2f\n", type.getLabel(), rev));
        }
        sb.append("--------------------------------------------------------------\n");
        sb.append("Top Popular Items Sold:\n");
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(a.itemSalesCount.entrySet());
        sorted.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        if (sorted.isEmpty()) {
            sb.append("  (No item sales recorded yet)\n");
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> e : sorted) {
                if (rank > 5) break;
                sb.append(String.format("  #%d %-28s : %d units sold\n", rank++, e.getKey(), e.getValue()));
            }
        }
        sb.append("==============================================================\n");
        return sb.toString();
    }
}
