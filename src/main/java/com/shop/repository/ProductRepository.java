package com.shop.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.shop.config.MongoConfig;
import com.shop.model.Product;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.*;

public class ProductRepository {

    private final MongoCollection<Document> collection;

    public ProductRepository() {
        MongoDatabase db = MongoConfig.getDatabase();
        this.collection  = db.getCollection("products");
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void insert(Product product) {
        Document doc = toDocument(product);
        collection.insertOne(doc);
        product.setId(doc.getObjectId("_id"));
    }

    // ─────────────────────────────────────────
    // READ — find all
    // ─────────────────────────────────────────
    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        for (Document doc : collection.find()) {
            list.add(toProduct(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — find by ID
    // ─────────────────────────────────────────
    public Product findById(ObjectId id) {
        Document doc = collection.find(Filters.eq("_id", id)).first();
        return doc != null ? toProduct(doc) : null;
    }

    // ─────────────────────────────────────────
    // READ — find by category (index: categoryId)
    // ─────────────────────────────────────────
    public List<Product> findByCategoryId(ObjectId categoryId) {
        List<Product> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("categoryId", categoryId))) {
            list.add(toProduct(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — search by name (index: name)
    // ─────────────────────────────────────────
    public List<Product> searchByName(String keyword) {
        List<Product> list = new ArrayList<>();
        Document filter = new Document("name",
                new Document("$regex", keyword).append("$options", "i"));
        for (Document doc : collection.find(filter)) {
            list.add(toProduct(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // UPDATE — full update
    // ─────────────────────────────────────────
    public boolean update(Product product) {
        Document specsDoc = new Document();
        if (product.getSpecifications() != null) {
            product.getSpecifications().forEach(specsDoc::append);
        }

        UpdateResult result = collection.updateOne(
                Filters.eq("_id", product.getId()),
                Updates.combine(
                        Updates.set("name",           product.getName()),
                        Updates.set("description",    product.getDescription()),
                        Updates.set("price",          product.getPrice()),
                        Updates.set("stock",          product.getStock()),
                        Updates.set("categoryId",     product.getCategoryId()),
                        Updates.set("brand",          product.getBrand()),
                        Updates.set("tags",           product.getTags()),
                        Updates.set("specifications", specsDoc)
                )
        );
        return result.getModifiedCount() > 0;
    }

    // ─────────────────────────────────────────
    // UPDATE — stock only (used in transactions)
    // ─────────────────────────────────────────
    public boolean updateStock(ObjectId id, int newStock) {
        UpdateResult result = collection.updateOne(
                Filters.eq("_id", id),
                Updates.set("stock", newStock)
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
    private Document toDocument(Product product) {
        Document specsDoc = new Document();
        if (product.getSpecifications() != null) {
            product.getSpecifications().forEach(specsDoc::append);
        }

        return new Document("name",           product.getName())
                .append("description",    product.getDescription())
                .append("price",          product.getPrice())
                .append("stock",          product.getStock())
                .append("categoryId",     product.getCategoryId())
                .append("brand",          product.getBrand())
                .append("tags",           product.getTags() != null
                        ? product.getTags() : new ArrayList<>())
                .append("specifications", specsDoc)
                .append("createdAt",      product.getCreatedAt() != null
                        ? product.getCreatedAt() : new Date());
    }

    // ─────────────────────────────────────────
    // MAPPING — Document → Model
    // ─────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private Product toProduct(Document doc) {
        Product product = new Product();
        product.setId(doc.getObjectId("_id"));
        product.setName(doc.getString("name"));
        product.setDescription(doc.getString("description"));
        product.setPrice(doc.getDouble("price") != null
                ? doc.getDouble("price") : 0.0);
        product.setStock(doc.getInteger("stock") != null
                ? doc.getInteger("stock") : 0);
        product.setCategoryId(doc.getObjectId("categoryId"));
        product.setBrand(doc.getString("brand"));
        product.setCreatedAt(doc.getDate("createdAt"));

        // Tags — stored as array
        List<String> tags = (List<String>) doc.get("tags");
        product.setTags(tags != null ? tags : new ArrayList<>());

        // Specifications — stored as embedded document
        Document specsDoc = doc.get("specifications", Document.class);
        if (specsDoc != null) {
            Map<String, String> specs = new HashMap<>();
            specsDoc.forEach((k, v) -> specs.put(k, v != null ? v.toString() : ""));
            product.setSpecifications(specs);
        }
        return product;
    }
}