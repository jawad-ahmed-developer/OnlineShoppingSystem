package com.shop.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.shop.config.MongoConfig;
import com.shop.model.Payment;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PaymentRepository {

    private final MongoCollection<Document> collection;

    public PaymentRepository() {
        MongoDatabase db = MongoConfig.getDatabase();
        this.collection  = db.getCollection("payments");
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void insert(Payment payment) {
        Document doc = toDocument(payment);
        collection.insertOne(doc);
        payment.setId(doc.getObjectId("_id"));
    }

    // ─────────────────────────────────────────
    // READ — find all
    // ─────────────────────────────────────────
    public List<Payment> findAll() {
        List<Payment> list = new ArrayList<>();
        for (Document doc : collection.find()) {
            list.add(toPayment(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — find by ID
    // ─────────────────────────────────────────
    public Payment findById(ObjectId id) {
        Document doc = collection.find(
                Filters.eq("_id", id)).first();
        return doc != null ? toPayment(doc) : null;
    }

    // ─────────────────────────────────────────
    // READ — find by orderId (index)
    // ─────────────────────────────────────────
    public Payment findByOrderId(ObjectId orderId) {
        Document doc = collection.find(
                Filters.eq("orderId", orderId)).first();
        return doc != null ? toPayment(doc) : null;
    }

    // ─────────────────────────────────────────
    // READ — find by payment status (new)
    // ─────────────────────────────────────────
    public List<Payment> findByStatus(String status) {
        List<Payment> list = new ArrayList<>();
        for (Document doc : collection.find(
                Filters.eq("paymentStatus", status))) {
            list.add(toPayment(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // UPDATE — status by ObjectId
    // ─────────────────────────────────────────
    public boolean updateStatus(ObjectId id,
                                String status) {
        UpdateResult result = collection.updateOne(
                Filters.eq("_id", id),
                Updates.set("paymentStatus", status));
        return result.getModifiedCount() > 0;
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean delete(ObjectId id) {
        DeleteResult result = collection.deleteOne(
                Filters.eq("_id", id));
        return result.getDeletedCount() > 0;
    }

    // ─────────────────────────────────────────
    // COUNT
    // ─────────────────────────────────────────
    public long count() {
        return collection.countDocuments();
    }

    // ─────────────────────────────────────────
    // MAPPING — Model → Document
    // ─────────────────────────────────────────
    private Document toDocument(Payment payment) {
        return new Document("orderId",
                payment.getOrderId())
                .append("amount",
                        payment.getAmount())
                .append("paymentMethod",
                        payment.getPaymentMethod())
                .append("paymentStatus",
                        payment.getPaymentStatus())
                .append("transactionDate",
                        payment.getTransactionDate() != null
                                ? payment.getTransactionDate()
                                : new Date());
    }

    // ─────────────────────────────────────────
    // MAPPING — Document → Model
    // ─────────────────────────────────────────
    private Payment toPayment(Document doc) {
        Payment payment = new Payment();
        payment.setId(doc.getObjectId("_id"));
        payment.setOrderId(doc.getObjectId("orderId"));
        payment.setAmount(
                doc.getDouble("amount") != null
                        ? doc.getDouble("amount") : 0.0);
        payment.setPaymentMethod(
                doc.getString("paymentMethod"));
        payment.setPaymentStatus(
                doc.getString("paymentStatus"));
        payment.setTransactionDate(
                doc.getDate("transactionDate"));
        return payment;
    }
}