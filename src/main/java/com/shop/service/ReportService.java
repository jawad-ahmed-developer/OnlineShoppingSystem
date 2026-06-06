package com.shop.service;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.shop.config.MongoConfig;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportService {

    private final MongoDatabase db;

    public ReportService() {
        this.db = MongoConfig.getDatabase();
    }

    // ─────────────────────────────────────────
    // REPORT A — Total Revenue & Sales Summary
    // Aggregation: $group on orders
    // ─────────────────────────────────────────
    public List<Document> getTotalRevenue() {
        MongoCollection<Document> orders = db.getCollection("orders");

        List<Document> pipeline = Arrays.asList(
                new Document("$group", new Document("_id", "$status")
                        .append("totalRevenue", new Document("$sum", "$totalAmount"))
                        .append("orderCount",   new Document("$sum", 1))),
                new Document("$sort", new Document("totalRevenue", -1))
        );

        List<Document> results = new ArrayList<>();
        orders.aggregate(pipeline).into(results);
        return results;
    }

    // ─────────────────────────────────────────
    // REPORT B — Orders Per User
    // Aggregation: $group + $lookup (join users)
    // ─────────────────────────────────────────
    public List<Document> getOrdersPerUser() {
        MongoCollection<Document> orders = db.getCollection("orders");

        List<Document> pipeline = Arrays.asList(

                // Group orders by userId
                new Document("$group", new Document("_id", "$userId")
                        .append("orderCount",  new Document("$sum", 1))
                        .append("totalSpent",  new Document("$sum", "$totalAmount"))),

                // Lookup user info from users collection
                new Document("$lookup", new Document("from", "users")
                        .append("localField",   "_id")
                        .append("foreignField", "_id")
                        .append("as",           "userInfo")),

                // Unwind the user array
                new Document("$unwind", new Document("path", "$userInfo")
                        .append("preserveNullAndEmptyArrays", true)),

                // Project only needed fields
                new Document("$project", new Document("_id", 0)
                        .append("userName",   "$userInfo.name")
                        .append("email",      "$userInfo.email")
                        .append("orderCount", 1)
                        .append("totalSpent", 1)),

                new Document("$sort", new Document("orderCount", -1))
        );

        List<Document> results = new ArrayList<>();
        orders.aggregate(pipeline).into(results);
        return results;
    }

    // ─────────────────────────────────────────
    // REPORT C — Average Product Rating
    // Aggregation: $group + $lookup (join products)
    // ─────────────────────────────────────────
    public List<Document> getAverageProductRatings() {
        MongoCollection<Document> reviews = db.getCollection("reviews");

        List<Document> pipeline = Arrays.asList(

                // Group by productId, calculate average rating
                new Document("$group", new Document("_id", "$productId")
                        .append("avgRating",   new Document("$avg", "$rating"))
                        .append("totalReviews",new Document("$sum", 1))),

                // Lookup product name
                new Document("$lookup", new Document("from", "products")
                        .append("localField",   "_id")
                        .append("foreignField", "_id")
                        .append("as",           "productInfo")),

                new Document("$unwind", new Document("path", "$productInfo")
                        .append("preserveNullAndEmptyArrays", true)),

                new Document("$project", new Document("_id", 0)
                        .append("productName",  "$productInfo.name")
                        .append("brand",        "$productInfo.brand")
                        .append("avgRating",    new Document("$round",
                                Arrays.asList("$avgRating", 2)))
                        .append("totalReviews", 1)),

                new Document("$sort", new Document("avgRating", -1))
        );

        List<Document> results = new ArrayList<>();
        reviews.aggregate(pipeline).into(results);
        return results;
    }

    // ─────────────────────────────────────────
    // REPORT D — Top Selling Products
    // Aggregation: $unwind + $group on orders.products
    // ─────────────────────────────────────────
    public List<Document> getTopSellingProducts() {
        MongoCollection<Document> orders = db.getCollection("orders");

        List<Document> pipeline = Arrays.asList(

                // Only count delivered orders
                new Document("$match", new Document("status", "Delivered")),

                // Unwind embedded products array
                new Document("$unwind", "$products"),

                // Group by productId, sum quantities sold
                new Document("$group", new Document("_id", "$products.productId")
                        .append("productName",  new Document("$first", "$products.name"))
                        .append("totalSold",    new Document("$sum",   "$products.quantity"))
                        .append("totalRevenue", new Document("$sum",
                                new Document("$multiply",
                                        Arrays.asList("$products.price", "$products.quantity"))))),

                new Document("$sort",  new Document("totalSold", -1)),
                new Document("$limit", 10),

                new Document("$project", new Document("_id", 0)
                        .append("productName",  1)
                        .append("totalSold",    1)
                        .append("totalRevenue", new Document("$round",
                                Arrays.asList("$totalRevenue", 2))))
        );

        List<Document> results = new ArrayList<>();
        orders.aggregate(pipeline).into(results);
        return results;
    }

    // ─────────────────────────────────────────
    // REPORT E — Orders with Full User Info
    // Aggregation: $lookup + $unwind + $project
    // ─────────────────────────────────────────
    public List<Document> getOrdersWithUserInfo() {
        MongoCollection<Document> orders = db.getCollection("orders");

        List<Document> pipeline = Arrays.asList(

                new Document("$lookup", new Document("from", "users")
                        .append("localField",   "userId")
                        .append("foreignField", "_id")
                        .append("as",           "user")),

                new Document("$unwind", new Document("path", "$user")
                        .append("preserveNullAndEmptyArrays", true)),

                new Document("$project", new Document("_id", 1)
                        .append("userName",    "$user.name")
                        .append("userEmail",   "$user.email")
                        .append("status",      1)
                        .append("totalAmount", 1)
                        .append("orderedAt",   1)),

                new Document("$sort", new Document("orderedAt", -1))
        );

        List<Document> results = new ArrayList<>();
        orders.aggregate(pipeline).into(results);
        return results;
    }

    // ─────────────────────────────────────────
    // REPORT F — Product Reviews with User Info
    // Aggregation: $lookup users + $lookup products
    // ─────────────────────────────────────────
    public List<Document> getReviewsWithDetails() {
        MongoCollection<Document> reviews = db.getCollection("reviews");

        List<Document> pipeline = Arrays.asList(

                // Join user
                new Document("$lookup", new Document("from", "users")
                        .append("localField",   "userId")
                        .append("foreignField", "_id")
                        .append("as",           "user")),
                new Document("$unwind", new Document("path", "$user")
                        .append("preserveNullAndEmptyArrays", true)),

                // Join product
                new Document("$lookup", new Document("from", "products")
                        .append("localField",   "productId")
                        .append("foreignField", "_id")
                        .append("as",           "product")),
                new Document("$unwind", new Document("path", "$product")
                        .append("preserveNullAndEmptyArrays", true)),

                new Document("$project", new Document("_id", 0)
                        .append("userName",    "$user.name")
                        .append("productName", "$product.name")
                        .append("rating",      1)
                        .append("comment",     1)
                        .append("createdAt",   1)),

                new Document("$sort", new Document("createdAt", -1))
        );

        List<Document> results = new ArrayList<>();
        reviews.aggregate(pipeline).into(results);
        return results;
    }
}