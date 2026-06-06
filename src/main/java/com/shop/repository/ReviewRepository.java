package com.shop.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.result.DeleteResult;
import com.shop.config.MongoConfig;
import com.shop.model.Review;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReviewRepository {

    private final MongoCollection<Document> collection;

    public ReviewRepository() {
        MongoDatabase db = MongoConfig.getDatabase();
        this.collection  = db.getCollection("reviews");
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void insert(Review review) {
        Document doc = toDocument(review);
        collection.insertOne(doc);
        review.setId(doc.getObjectId("_id"));
    }

    // ─────────────────────────────────────────
    // READ — find all
    // ─────────────────────────────────────────
    public List<Review> findAll() {
        List<Review> list = new ArrayList<>();
        for (Document doc : collection.find()) {
            list.add(toReview(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — find by productId (index: productId)
    // ─────────────────────────────────────────
    public List<Review> findByProductId(ObjectId productId) {
        List<Review> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("productId", productId))) {
            list.add(toReview(doc));
        }
        return list;
    }

    // ─────────────────────────────────────────
    // READ — find by userId
    // ─────────────────────────────────────────
    public List<Review> findByUserId(ObjectId userId) {
        List<Review> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("userId", userId))) {
            list.add(toReview(doc));
        }
        return list;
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
    private Document toDocument(Review review) {
        return new Document("userId",    review.getUserId())
                .append("productId", review.getProductId())
                .append("rating",    review.getRating())
                .append("comment",   review.getComment())
                .append("createdAt", review.getCreatedAt() != null
                        ? review.getCreatedAt() : new Date());
    }

    // ─────────────────────────────────────────
    // MAPPING — Document → Model
    // ─────────────────────────────────────────
    private Review toReview(Document doc) {
        Review review = new Review();
        review.setId(doc.getObjectId("_id"));
        review.setUserId(doc.getObjectId("userId"));
        review.setProductId(doc.getObjectId("productId"));
        review.setRating(doc.getInteger("rating") != null
                ? doc.getInteger("rating") : 1);
        review.setComment(doc.getString("comment"));
        review.setCreatedAt(doc.getDate("createdAt"));
        return review;
    }
}