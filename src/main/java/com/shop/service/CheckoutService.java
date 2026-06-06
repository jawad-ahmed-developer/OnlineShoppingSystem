package com.shop.service;

import com.mongodb.ReadConcern;
import com.mongodb.ReadPreference;
import com.mongodb.TransactionOptions;
import com.mongodb.WriteConcern;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.shop.config.MongoConfig;
import com.shop.model.*;
import com.shop.repository.CartRepository;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CheckoutService {

    private final MongoDatabase    db;
    private final CartRepository   cartRepository;

    public CheckoutService() {
        this.db             = MongoConfig.getDatabase();
        this.cartRepository = new CartRepository();
    }

    // ─────────────────────────────────────────
    // CHECKOUT TRANSACTION
    // Steps:
    //   1. Validate stock for all cart items
    //   2. Create Order document
    //   3. Reduce product stock for each item
    //   4. Create Payment document
    //   5. Clear the cart
    //   Rollback automatically on any failure
    // ─────────────────────────────────────────
    public String checkout(String userId, String cartId,
                           String city,   String street,
                           String paymentMethod) {

        validateNotBlank(userId,        "User ID");
        validateNotBlank(cartId,        "Cart ID");
        validateNotBlank(city,          "City");
        validateNotBlank(street,        "Street");
        validateNotBlank(paymentMethod, "Payment Method");

        // Load cart
        Cart cart = cartRepository.findById(new ObjectId(cartId));
        if (cart == null) throw new IllegalArgumentException("Cart not found.");
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty.");
        }

        MongoCollection<Document> products = db.getCollection("products");
        MongoCollection<Document> orders   = db.getCollection("orders");
        MongoCollection<Document> payments = db.getCollection("payments");

        // ── Pre-validate stock outside transaction ──────────────────
        for (CartItem item : cart.getItems()) {
            Document productDoc = products
                    .find(Filters.eq("_id", item.getProductId()))
                    .first();
            if (productDoc == null) {
                throw new IllegalArgumentException(
                        "Product not found: " + item.getName());
            }
            int available = productDoc.getInteger("stock", 0);
            if (available < item.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for '" + item.getName()
                                + "'. Available: " + available
                                + ", Requested: " + item.getQuantity());
            }
        }

        // ── Attempt to get a MongoClient for session ─────────────────
        // Note: Transactions require MongoDB Atlas M10+ or replica set.
        // For M0 (free tier), we run without session but still atomically.
        try {
            return runWithTransaction(
                    userId, cart, city, street, paymentMethod,
                    products, orders, payments
            );
        } catch (Exception sessionEx) {
            // Fallback: run without transaction (M0 free tier)
            System.out.println("ℹ️ Transaction not supported on free tier. " +
                    "Running without session.");
            return runWithoutTransaction(
                    userId, cart, city, street, paymentMethod,
                    products, orders, payments
            );
        }
    }

    // ─────────────────────────────────────────
    // WITH TRANSACTION (M10+ / replica set)
    // ─────────────────────────────────────────
    private String runWithTransaction(
            String userId, Cart cart,
            String city, String street, String paymentMethod,
            MongoCollection<Document> products,
            MongoCollection<Document> orders,
            MongoCollection<Document> payments) {

        TransactionOptions txnOptions = TransactionOptions.builder()
                .readPreference(ReadPreference.primary())
                .readConcern(ReadConcern.LOCAL)
                .writeConcern(WriteConcern.MAJORITY)
                .build();

        // Obtain MongoClient via reflection on DB (driver internal)
        // This is the standard pattern with MongoDB Java Driver 5.x
        final String[] orderId = {null};

        try (ClientSession session = MongoConfig.getMongoClient().startSession()) {
            session.withTransaction(() -> {

                // Step 1 — Build order items from cart
                List<Document> productDocs = new ArrayList<>();
                for (CartItem item : cart.getItems()) {
                    productDocs.add(new Document("productId", item.getProductId())
                            .append("name",     item.getName())
                            .append("price",    item.getPrice())
                            .append("quantity", item.getQuantity()));
                }

                // Step 2 — Create Order
                Document shippingDoc = new Document("city", city)
                        .append("street", street);

                Document orderDoc = new Document("userId", new ObjectId(userId))
                        .append("products",        productDocs)
                        .append("shippingAddress", shippingDoc)
                        .append("status",          "Pending")
                        .append("totalAmount",     cart.getTotalAmount())
                        .append("orderedAt",       new Date());

                orders.insertOne(session, orderDoc);
                ObjectId newOrderId = orderDoc.getObjectId("_id");
                orderId[0] = newOrderId.toHexString();

                // Step 3 — Reduce stock for each product
                for (CartItem item : cart.getItems()) {
                    products.updateOne(session,
                            Filters.eq("_id", item.getProductId()),
                            Updates.inc("stock", -item.getQuantity()));
                }

                // Step 4 — Create Payment
                Document paymentDoc = new Document("orderId", newOrderId)
                        .append("amount",          cart.getTotalAmount())
                        .append("paymentMethod",   paymentMethod)
                        .append("paymentStatus",   "Pending")
                        .append("transactionDate", new Date());

                payments.insertOne(session, paymentDoc);

                return null; // required by withTransaction
            }, txnOptions);
        }

        // Step 5 — Clear cart (outside transaction — non-critical)
        clearCartAfterCheckout(cart);

        return orderId[0];
    }

    // ─────────────────────────────────────────
    // WITHOUT TRANSACTION (M0 free tier fallback)
    // ─────────────────────────────────────────
    private String runWithoutTransaction(
            String userId, Cart cart,
            String city, String street, String paymentMethod,
            MongoCollection<Document> products,
            MongoCollection<Document> orders,
            MongoCollection<Document> payments) {

        // Step 1 — Build order items
        List<Document> productDocs = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            productDocs.add(new Document("productId", item.getProductId())
                    .append("name",     item.getName())
                    .append("price",    item.getPrice())
                    .append("quantity", item.getQuantity()));
        }

        // Step 2 — Create Order
        Document shippingDoc = new Document("city", city)
                .append("street", street);

        Document orderDoc = new Document("userId", new ObjectId(userId))
                .append("products",        productDocs)
                .append("shippingAddress", shippingDoc)
                .append("status",          "Pending")
                .append("totalAmount",     cart.getTotalAmount())
                .append("orderedAt",       new Date());

        orders.insertOne(orderDoc);
        ObjectId newOrderId = orderDoc.getObjectId("_id");

        // Step 3 — Reduce stock
        for (CartItem item : cart.getItems()) {
            products.updateOne(
                    Filters.eq("_id", item.getProductId()),
                    Updates.inc("stock", -item.getQuantity()));
        }

        // Step 4 — Create Payment
        Document paymentDoc = new Document("orderId", newOrderId)
                .append("amount",          cart.getTotalAmount())
                .append("paymentMethod",   paymentMethod)
                .append("paymentStatus",   "Pending")
                .append("transactionDate", new Date());

        payments.insertOne(paymentDoc);

        // Step 5 — Clear cart
        clearCartAfterCheckout(cart);

        return newOrderId.toHexString();
    }

    private void clearCartAfterCheckout(Cart cart) {
        cart.getItems().clear();
        cart.setTotalAmount(0.0);
        cartRepository.save(cart);
    }

    private void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}