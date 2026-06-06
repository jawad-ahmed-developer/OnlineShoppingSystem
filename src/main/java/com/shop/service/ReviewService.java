package com.shop.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.shop.config.MongoConfig;
import com.shop.model.Product;
import com.shop.model.Review;
import com.shop.model.User;
import com.shop.repository.ProductRepository;
import com.shop.repository.ReviewRepository;
import com.shop.repository.UserRepository;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ReviewService {

    private final ReviewRepository  reviewRepository;
    private final UserRepository    userRepository;
    private final ProductRepository productRepository;
    private final MongoDatabase     db;

    public ReviewService() {
        this.reviewRepository  = new ReviewRepository();
        this.userRepository    = new UserRepository();
        this.productRepository = new ProductRepository();
        this.db                = MongoConfig.getDatabase();
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void addReview(String userId,
                          String productId,
                          int    rating,
                          String comment) {

        validateNotBlank(userId,    "User ID");
        validateNotBlank(productId, "Product ID");
        validateNotBlank(comment,   "Comment");

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5.");
        }

        // Verify the user actually purchased and
        // received this product
        if (!hasUserDeliveredProduct(userId, productId)) {
            throw new IllegalArgumentException(
                    "This user has not received this product "
                            + "in a Delivered order.");
        }

        Review review = new Review(
                new ObjectId(userId),
                new ObjectId(productId),
                rating,
                comment.trim()
        );
        reviewRepository.insert(review);
    }

    // ─────────────────────────────────────────
    // READ — all reviews
    // ─────────────────────────────────────────
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public List<Review> getReviewsByProduct(
            String productId) {
        validateNotBlank(productId, "Product ID");
        return reviewRepository.findByProductId(
                new ObjectId(productId));
    }

    public List<Review> getReviewsByUser(String userId) {
        validateNotBlank(userId, "User ID");
        return reviewRepository.findByUserId(
                new ObjectId(userId));
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean deleteReview(String id) {
        validateNotBlank(id, "Review ID");
        return reviewRepository.delete(new ObjectId(id));
    }

    // ─────────────────────────────────────────
    // COUNT
    // ─────────────────────────────────────────
    public long getTotalReviews() {
        return reviewRepository.count();
    }

    // ─────────────────────────────────────────
    // NEW — Get users who have at least one
    //       Delivered order
    // ─────────────────────────────────────────
    public List<User> getUsersWithDeliveredOrders() {
        MongoCollection<Document> orders =
                db.getCollection("orders");

        // Find all distinct userIds from
        // Delivered orders
        Set<ObjectId> deliveredUserIds = new HashSet<>();

        for (Document doc : orders.find(
                new Document("status", "Delivered"))) {
            ObjectId uid = doc.getObjectId("userId");
            if (uid != null) {
                deliveredUserIds.add(uid);
            }
        }

        // Fetch full User objects for those IDs
        List<User> result = new ArrayList<>();
        for (ObjectId uid : deliveredUserIds) {
            User u = userRepository.findById(uid);
            if (u != null) result.add(u);
        }

        // Sort by name for clean display
        result.sort((a, b) ->
                a.getName().compareToIgnoreCase(b.getName()));

        return result;
    }

    // ─────────────────────────────────────────
    // NEW — Get products a specific user has
    //       received in Delivered orders
    //       (these are the reviewable products)
    // ─────────────────────────────────────────
    public List<Product> getDeliveredProductsForUser(
            String userId) {

        validateNotBlank(userId, "User ID");
        ObjectId uid = new ObjectId(userId);

        MongoCollection<Document> orders =
                db.getCollection("orders");

        // Collect unique productIds from all
        // Delivered orders of this user
        Set<ObjectId> productIds = new HashSet<>();

        for (Document doc : orders.find(
                new Document("userId", uid)
                        .append("status", "Delivered"))) {

            @SuppressWarnings("unchecked")
            List<Document> products =
                    (List<Document>) doc.get("products");

            if (products != null) {
                for (Document p : products) {
                    ObjectId pid =
                            p.getObjectId("productId");
                    if (pid != null) {
                        productIds.add(pid);
                    }
                }
            }
        }

        // Fetch full Product objects
        List<Product> result = new ArrayList<>();
        for (ObjectId pid : productIds) {
            Product p = productRepository.findById(pid);
            if (p != null) result.add(p);
        }

        // Sort by name
        result.sort((a, b) ->
                a.getName().compareToIgnoreCase(b.getName()));

        return result;
    }

    // ─────────────────────────────────────────
    // HELPER — verify user received product
    // ─────────────────────────────────────────
    private boolean hasUserDeliveredProduct(
            String userId, String productId) {

        List<Product> deliveredProducts =
                getDeliveredProductsForUser(userId);

        ObjectId pid = new ObjectId(productId);
        return deliveredProducts.stream()
                .anyMatch(p -> p.getId().equals(pid));
    }

    // ─────────────────────────────────────────
    // VALIDATION HELPER
    // ─────────────────────────────────────────
    private void validateNotBlank(String value,
                                  String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }
    }
}