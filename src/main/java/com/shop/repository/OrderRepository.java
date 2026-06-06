package com.shop.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.shop.config.MongoConfig;
import com.shop.model.Address;
import com.shop.model.Order;
import com.shop.model.OrderItem;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderRepository {

    private final MongoCollection<Document> collection;

    public OrderRepository() {
        MongoDatabase db = MongoConfig.getDatabase();
        this.collection  = db.getCollection("orders");
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void insert(Order order) {
        Document doc = toDocument(order);
        collection.insertOne(doc);
        order.setId(doc.getObjectId("_id"));
    }

    // ─────────────────────────────────────────
    // READ — find all
    // ─────────────────────────────────────────
    public List<Order> findAll() {
        List<Order> list = new ArrayList<>();
        for (Document doc : collection.find()) {
            list.add(toOrder(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — find by ID
    // ─────────────────────────────────────────
    public Order findById(ObjectId id) {
        Document doc = collection.find(Filters.eq("_id", id)).first();
        return doc != null ? toOrder(doc) : null;
    }

    // ─────────────────────────────────────────
    // READ — find by userId (index: userId)
    // ─────────────────────────────────────────
    public List<Order> findByUserId(ObjectId userId) {
        List<Order> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("userId", userId))) {
            list.add(toOrder(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — find by status
    // ─────────────────────────────────────────
    public List<Order> findByStatus(String status) {
        List<Order> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("status", status))) {
            list.add(toOrder(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // UPDATE — status only
    // ─────────────────────────────────────────
    public boolean updateStatus(ObjectId id, String status) {
        UpdateResult result = collection.updateOne(
                Filters.eq("_id", id),
                Updates.set("status", status)
        );
        return result.getModifiedCount() > 0;
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean delete(ObjectId id) {
        DeleteResult result = collection.deleteOne(Filters.eq("_id", id));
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
    private Document toDocument(Order order) {
        List<Document> productDocs = new ArrayList<>();
        if (order.getProducts() != null) {
            for (OrderItem item : order.getProducts()) {
                productDocs.add(new Document("productId", item.getProductId())
                        .append("name",     item.getName())
                        .append("price",    item.getPrice())
                        .append("quantity", item.getQuantity()));
            }
        }

        Document shippingDoc = new Document();
        if (order.getShippingAddress() != null) {
            shippingDoc.append("city",   order.getShippingAddress().getCity())
                    .append("street", order.getShippingAddress().getStreet());
        }

        return new Document("userId",          order.getUserId())
                .append("products",        productDocs)
                .append("shippingAddress", shippingDoc)
                .append("status",          order.getStatus())
                .append("totalAmount",     order.getTotalAmount())
                .append("orderedAt",       order.getOrderedAt() != null
                        ? order.getOrderedAt() : new Date());
    }

    // ─────────────────────────────────────────
    // MAPPING — Document → Model
    // ─────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private Order toOrder(Document doc) {
        Order order = new Order();
        order.setId(doc.getObjectId("_id"));
        order.setUserId(doc.getObjectId("userId"));
        order.setStatus(doc.getString("status"));
        order.setTotalAmount(doc.getDouble("totalAmount") != null
                ? doc.getDouble("totalAmount") : 0.0);
        order.setOrderedAt(doc.getDate("orderedAt"));

        // Embedded products array
        List<OrderItem> items = new ArrayList<>();
        List<Document>  itemDocs = (List<Document>) doc.get("products");
        if (itemDocs != null) {
            for (Document itemDoc : itemDocs) {
                OrderItem item = new OrderItem();
                item.setProductId(itemDoc.getObjectId("productId"));
                item.setName(itemDoc.getString("name"));
                item.setPrice(itemDoc.getDouble("price") != null
                        ? itemDoc.getDouble("price") : 0.0);
                item.setQuantity(itemDoc.getInteger("quantity") != null
                        ? itemDoc.getInteger("quantity") : 1);
                items.add(item);
            }
        }
        order.setProducts(items);

        // Embedded shippingAddress
        Document shipDoc = doc.get("shippingAddress", Document.class);
        if (shipDoc != null) {
            Address addr = new Address();
            addr.setCity(shipDoc.getString("city"));
            addr.setStreet(shipDoc.getString("street"));
            order.setShippingAddress(addr);
        }
        return order;
    }
}