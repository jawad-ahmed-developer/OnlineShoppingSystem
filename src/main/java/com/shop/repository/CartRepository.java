package com.shop.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.DeleteResult;
import com.shop.config.MongoConfig;
import com.shop.model.Cart;
import com.shop.model.CartItem;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class CartRepository {

    private final MongoCollection<Document> collection;

    public CartRepository() {
        MongoDatabase db = MongoConfig.getDatabase();
        this.collection  = db.getCollection("carts");
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void insert(Cart cart) {
        Document doc = toDocument(cart);
        collection.insertOne(doc);
        cart.setId(doc.getObjectId("_id"));
    }

    // ─────────────────────────────────────────
    // READ — find all
    // ─────────────────────────────────────────
    public List<Cart> findAll() {
        List<Cart> list = new ArrayList<>();
        for (Document doc : collection.find()) {
            list.add(toCart(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — find by userId
    // ─────────────────────────────────────────
    public Cart findByUserId(ObjectId userId) {
        Document doc = collection.find(Filters.eq("userId", userId)).first();
        return doc != null ? toCart(doc) : null;
    }

    // ─────────────────────────────────────────
    // READ — find by ID
    // ─────────────────────────────────────────
    public Cart findById(ObjectId id) {
        Document doc = collection.find(Filters.eq("_id", id)).first();
        return doc != null ? toCart(doc) : null;
    }

    // ─────────────────────────────────────────
    // UPDATE — replace full cart document
    // ─────────────────────────────────────────
    public void save(Cart cart) {
        cart.recalculateTotal();
        Document doc = toDocument(cart);
        if (cart.getId() != null) {
            doc.append("_id", cart.getId());
            collection.replaceOne(
                    Filters.eq("_id", cart.getId()),
                    doc,
                    new ReplaceOptions().upsert(true)
            );
        } else {
            collection.insertOne(doc);
            cart.setId(doc.getObjectId("_id"));
        }
    }

    // ─────────────────────────────────────────
    // DELETE — by cart ID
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
    private Document toDocument(Cart cart) {
        List<Document> itemDocs = new ArrayList<>();
        if (cart.getItems() != null) {
            for (CartItem item : cart.getItems()) {
                itemDocs.add(new Document("productId", item.getProductId())
                        .append("name",      item.getName())
                        .append("price",     item.getPrice())
                        .append("quantity",  item.getQuantity()));
            }
        }
        return new Document("userId",      cart.getUserId())
                .append("items",       itemDocs)
                .append("totalAmount", cart.getTotalAmount());
    }

    // ─────────────────────────────────────────
    // MAPPING — Document → Model
    // ─────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private Cart toCart(Document doc) {
        Cart cart = new Cart();
        cart.setId(doc.getObjectId("_id"));
        cart.setUserId(doc.getObjectId("userId"));
        cart.setTotalAmount(doc.getDouble("totalAmount") != null
                ? doc.getDouble("totalAmount") : 0.0);

        List<CartItem> items = new ArrayList<>();
        List<Document> itemDocs = (List<Document>) doc.get("items");
        if (itemDocs != null) {
            for (Document itemDoc : itemDocs) {
                CartItem item = new CartItem();
                item.setProductId(itemDoc.getObjectId("productId"));
                item.setName(itemDoc.getString("name"));
                item.setPrice(itemDoc.getDouble("price") != null
                        ? itemDoc.getDouble("price") : 0.0);
                item.setQuantity(itemDoc.getInteger("quantity") != null
                        ? itemDoc.getInteger("quantity") : 1);
                items.add(item);
            }
        }
        cart.setItems(items);
        return cart;
    }
}