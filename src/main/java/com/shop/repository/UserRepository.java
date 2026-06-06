package com.shop.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.shop.config.MongoConfig;
import com.shop.model.Address;
import com.shop.model.User;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class UserRepository {

    private final MongoCollection<Document> collection;

    public UserRepository() {
        MongoDatabase db = MongoConfig.getDatabase();
        this.collection  = db.getCollection("users");
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void insert(User user) {
        Document doc = toDocument(user);
        collection.insertOne(doc);
        user.setId(doc.getObjectId("_id"));
    }

    // ─────────────────────────────────────────
    // READ — find all
    // ─────────────────────────────────────────
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        for (Document doc : collection.find()) {
            users.add(toUser(doc));
        }
        return users;
    }

    // ─────────────────────────────────────────
    // READ — find by ID
    // ─────────────────────────────────────────
    public User findById(ObjectId id) {
        Document doc = collection.find(Filters.eq("_id", id)).first();
        return doc != null ? toUser(doc) : null;
    }

    // ─────────────────────────────────────────
    // READ — find by email (unique index)
    // ─────────────────────────────────────────
    public User findByEmail(String email) {
        Document doc = collection.find(Filters.eq("email", email)).first();
        return doc != null ? toUser(doc) : null;
    }

    // ─────────────────────────────────────────
    // READ — search by name (case-insensitive)
    // ─────────────────────────────────────────
    public List<User> searchByName(String keyword) {
        List<User> users = new ArrayList<>();
        Document filter  = new Document("name",
                new Document("$regex", keyword).append("$options", "i"));
        for (Document doc : collection.find(filter)) {
            users.add(toUser(doc));
        }
        return users;
    }

    // ─────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────
    public boolean update(User user) {
        Document addressDoc = new Document("city",    user.getAddress().getCity())
                .append("street",  user.getAddress().getStreet())
                .append("zipCode", user.getAddress().getZipCode());

        UpdateResult result = collection.updateOne(
                Filters.eq("_id", user.getId()),
                Updates.combine(
                        Updates.set("name",    user.getName()),
                        Updates.set("email",   user.getEmail()),
                        Updates.set("password",user.getPassword()),
                        Updates.set("phone",   user.getPhone()),
                        Updates.set("role",    user.getRole()),
                        Updates.set("address", addressDoc)
                )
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
    private Document toDocument(User user) {
        Document addressDoc = new Document("city",    user.getAddress().getCity())
                .append("street",  user.getAddress().getStreet())
                .append("zipCode", user.getAddress().getZipCode());

        return new Document("name",      user.getName())
                .append("email",     user.getEmail())
                .append("password",  user.getPassword())
                .append("phone",     user.getPhone())
                .append("role",      user.getRole())
                .append("address",   addressDoc)
                .append("createdAt", user.getCreatedAt() != null
                        ? user.getCreatedAt() : new Date());
    }

    // ─────────────────────────────────────────
    // MAPPING — Document → Model
    // ─────────────────────────────────────────
    private User toUser(Document doc) {
        User user = new User();
        user.setId(doc.getObjectId("_id"));
        user.setName(doc.getString("name"));
        user.setEmail(doc.getString("email"));
        user.setPassword(doc.getString("password"));
        user.setPhone(doc.getString("phone"));
        user.setRole(doc.getString("role"));
        user.setCreatedAt(doc.getDate("createdAt"));

        Document addrDoc = doc.get("address", Document.class);
        if (addrDoc != null) {
            Address address = new Address(
                    addrDoc.getString("city"),
                    addrDoc.getString("street"),
                    addrDoc.getString("zipCode")
            );
            user.setAddress(address);
        }
        return user;
    }
}