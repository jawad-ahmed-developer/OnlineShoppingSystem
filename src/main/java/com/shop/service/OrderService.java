package com.shop.service;

import com.shop.model.Address;
import com.shop.model.Order;
import com.shop.model.OrderItem;
import com.shop.repository.OrderRepository;
import org.bson.types.ObjectId;

import java.util.List;

public class OrderService {

    private final OrderRepository orderRepository;
    // Lazy reference — avoids circular constructor
    private PaymentService paymentService;

    public OrderService() {
        this.orderRepository = new OrderRepository();
    }

    // Called lazily to avoid circular dependency
    private PaymentService getPaymentService() {
        if (paymentService == null) {
            paymentService = new PaymentService();
        }
        return paymentService;
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void createOrder(ObjectId userId,
                            List<OrderItem> items,
                            String city,
                            String street) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID cannot be null.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must have at least one product.");
        }
        validateNotBlank(city,   "City");
        validateNotBlank(street, "Street");

        double total = items.stream()
                .mapToDouble(i ->
                        i.getPrice() * i.getQuantity())
                .sum();

        Address shipping = new Address(
                city.trim(), street.trim(), "");
        Order order = new Order(
                userId, items, shipping, total);
        orderRepository.insert(order);
    }

    // ─────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(String id) {
        validateNotBlank(id, "Order ID");
        return orderRepository.findById(
                new ObjectId(id));
    }

    public List<Order> getOrdersByUser(String userId) {
        validateNotBlank(userId, "User ID");
        return orderRepository.findByUserId(
                new ObjectId(userId));
    }

    public List<Order> getOrdersByStatus(
            String status) {
        validateNotBlank(status, "Status");
        return orderRepository.findByStatus(status);
    }

    public List<Order> searchOrders(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return orderRepository.findAll();
        }
        return orderRepository.findByStatus(
                keyword.trim());
    }

    // ─────────────────────────────────────────
    // UPDATE STATUS — with payment sync
    // ─────────────────────────────────────────
    public boolean updateOrderStatus(String id,
                                     String status) {
        validateNotBlank(id,     "Order ID");
        validateNotBlank(status, "Status");
        validateStatus(status);

        boolean updated = orderRepository.updateStatus(
                new ObjectId(id), status);

        // Sync payment if order cancelled
        if (updated) {
            getPaymentService()
                    .syncPaymentFromOrder(id, status);
        }
        return updated;
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean deleteOrder(String id) {
        validateNotBlank(id, "Order ID");
        return orderRepository.delete(
                new ObjectId(id));
    }

    // ─────────────────────────────────────────
    // COUNT
    // ─────────────────────────────────────────
    public long getTotalOrders() {
        return orderRepository.count();
    }

    // ─────────────────────────────────────────
    // VALID STATUSES
    // ─────────────────────────────────────────
    public static final String[] VALID_STATUSES = {
            Order.STATUS_PENDING,
            Order.STATUS_PROCESSING,
            Order.STATUS_SHIPPED,
            Order.STATUS_DELIVERED,
            Order.STATUS_CANCELLED
    };

    private void validateStatus(String status) {
        for (String s : VALID_STATUSES) {
            if (s.equals(status)) return;
        }
        throw new IllegalArgumentException(
                "Invalid status. Must be one of: "
                        + "Pending, Processing, Shipped, "
                        + "Delivered, Cancelled.");
    }

    private void validateNotBlank(String value,
                                  String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }
    }
}