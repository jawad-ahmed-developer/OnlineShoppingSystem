package com.shop.service;

import com.shop.model.Order;
import com.shop.model.Payment;
import com.shop.repository.OrderRepository;
import com.shop.repository.PaymentRepository;
import org.bson.types.ObjectId;

import java.util.List;

public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository   orderRepository;

    public PaymentService() {
        this.paymentRepository = new PaymentRepository();
        this.orderRepository   = new OrderRepository();
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void addPayment(String orderId,
                           double amount,
                           String paymentMethod,
                           String paymentStatus) {

        validateNotBlank(orderId,       "Order ID");
        validateNotBlank(paymentMethod, "Payment Method");
        validateNotBlank(paymentStatus, "Payment Status");

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }

        validateMethod(paymentMethod);
        validateStatus(paymentStatus);

        // Check order exists
        Order order = orderRepository.findById(
                new ObjectId(orderId));
        if (order == null) {
            throw new IllegalArgumentException(
                    "Order not found.");
        }

        // Prevent duplicate payment for same order
        Payment existing =
                paymentRepository.findByOrderId(
                        new ObjectId(orderId));
        if (existing != null) {
            throw new IllegalArgumentException(
                    "A payment already exists for "
                            + "this order. Update its status "
                            + "instead.");
        }

        Payment payment = new Payment(
                new ObjectId(orderId),
                amount,
                paymentMethod,
                paymentStatus
        );
        paymentRepository.insert(payment);
    }

    // ─────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPaymentsByStatus(
            String status) {
        validateNotBlank(status, "Status");
        return paymentRepository.findByStatus(status);
    }

    public Payment getPaymentById(String id) {
        validateNotBlank(id, "Payment ID");
        return paymentRepository.findById(
                new ObjectId(id));
    }

    public Payment getPaymentByOrderId(String orderId) {
        validateNotBlank(orderId, "Order ID");
        return paymentRepository.findByOrderId(
                new ObjectId(orderId));
    }

    // ─────────────────────────────────────────
    // UPDATE STATUS — with bidirectional sync
    // ─────────────────────────────────────────
    public boolean updatePaymentStatus(String id,
                                       String status) {
        validateNotBlank(id,     "Payment ID");
        validateNotBlank(status, "Status");
        validateStatus(status);

        Payment payment = paymentRepository.findById(
                new ObjectId(id));
        if (payment == null) {
            throw new IllegalArgumentException(
                    "Payment not found.");
        }

        boolean updated = paymentRepository.updateStatus(
                new ObjectId(id), status);

        if (updated) {
            syncOrderFromPayment(payment.getOrderId(),
                    status);
        }
        return updated;
    }

    // ─────────────────────────────────────────
    // SYNC — Payment status change →
    //        Update linked Order status
    //
    // Rules:
    //  Payment Paid      → Order stays as-is
    //  Payment Refunded  → Order = Cancelled
    //  Payment Failed    → Order = Pending
    //  Payment Pending   → no change
    // ─────────────────────────────────────────
    public void syncOrderFromPayment(ObjectId orderId,
                                     String paymentStatus) {
        if (orderId == null) return;

        String newOrderStatus = switch (paymentStatus) {
            case Payment.STATUS_REFUNDED -> Order.STATUS_CANCELLED;
            case Payment.STATUS_FAILED   -> Order.STATUS_PENDING;
            default                      -> null;
        };

        if (newOrderStatus != null) {
            orderRepository.updateStatus(
                    orderId, newOrderStatus);
        }
    }

    // ─────────────────────────────────────────
    // SYNC — Order cancelled →
    //        Update linked Payment status
    //
    // Rules:
    //  Order Cancelled + Payment Paid     → Refunded
    //  Order Cancelled + Payment Pending  → Failed
    //  Order Cancelled + Payment others   → no change
    // ─────────────────────────────────────────
    public void syncPaymentFromOrder(String orderId,
                                     String orderStatus) {
        validateNotBlank(orderId, "Order ID");
        if (!Order.STATUS_CANCELLED.equals(orderStatus)) {
            return; // only sync on cancellation
        }

        Payment payment = paymentRepository.findByOrderId(
                new ObjectId(orderId));
        if (payment == null) return;

        String current = payment.getPaymentStatus();
        String newStatus = switch (current) {
            case Payment.STATUS_PAID    ->
                    Payment.STATUS_REFUNDED;
            case Payment.STATUS_PENDING ->
                    Payment.STATUS_FAILED;
            default -> null; // already failed/refunded
        };

        if (newStatus != null) {
            paymentRepository.updateStatus(
                    payment.getId(), newStatus);
        }
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean deletePayment(String id) {
        validateNotBlank(id, "Payment ID");
        return paymentRepository.delete(
                new ObjectId(id));
    }

    // ─────────────────────────────────────────
    // COUNT
    // ─────────────────────────────────────────
    public long getTotalPayments() {
        return paymentRepository.count();
    }

    // ─────────────────────────────────────────
    // VALID VALUES
    // ─────────────────────────────────────────
    public static final String[] VALID_METHODS = {
            Payment.METHOD_COD,
            Payment.METHOD_CREDIT,
            Payment.METHOD_DEBIT,
            Payment.METHOD_EASYPAISA,
            Payment.METHOD_JAZZCASH
    };

    public static final String[] VALID_STATUSES = {
            Payment.STATUS_PENDING,
            Payment.STATUS_PAID,
            Payment.STATUS_FAILED,
            Payment.STATUS_REFUNDED
    };

    private void validateMethod(String method) {
        for (String m : VALID_METHODS) {
            if (m.equals(method)) return;
        }
        throw new IllegalArgumentException(
                "Invalid payment method.");
    }

    private void validateStatus(String status) {
        for (String s : VALID_STATUSES) {
            if (s.equals(status)) return;
        }
        throw new IllegalArgumentException(
                "Invalid payment status.");
    }

    private void validateNotBlank(String value,
                                  String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }
    }
}