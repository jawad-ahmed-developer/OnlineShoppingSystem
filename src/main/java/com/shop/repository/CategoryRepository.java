package com.shop.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import com.shop.config.MongoConfig;
import com.shop.model.Category;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {

    private final MongoCollection<Document> collection;

    public CategoryRepository() {
        MongoDatabase db = MongoConfig.getDatabase();
        this.collection  = db.getCollection("categories");
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void insert(Category category) {
        Document doc = toDocument(category);
        collection.insertOne(doc);
        category.setId(doc.getObjectId("_id"));
    }

    // ─────────────────────────────────────────
    // READ — find all
    // ─────────────────────────────────────────
    public List<Category> findAll() {
        List<Category> list = new ArrayList<>();
        for (Document doc : collection.find()) {
            list.add(toCategory(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — find by ID
    // ─────────────────────────────────────────
    public Category findById(ObjectId id) {
        Document doc = collection.find(Filters.eq("_id", id)).first();
        return doc != null ? toCategory(doc) : null;
    }

    // ─────────────────────────────────────────
    // READ — search by name
    // ─────────────────────────────────────────
    public List<Category> searchByName(String keyword) {
        List<Category> list = new ArrayList<>();
        Document filter = new Document("name",
                new Document("$regex", keyword).append("$options", "i"));
        for (Document doc : collection.find(filter)) {
            list.add(toCategory(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────
    public boolean update(Category category) {
        UpdateResult result = collection.updateOne(
                Filters.eq("_id", category.getId()),
                Updates.combine(
                        Updates.set("name",        category.getName()),
                        Updates.set("description", category.getDescription())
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
    // MAPPING
    // ─────────────────────────────────────────
    private Document toDocument(Category category) {
        return new Document("name",        category.getName())
                .append("description", category.getDescription());
    }

    private Category toCategory(Document doc) {
        Category category = new Category();
        category.setId(doc.getObjectId("_id"));
        category.setName(doc.getString("name"));
        category.setDescription(doc.getString("description"));
        return category;
    }
}