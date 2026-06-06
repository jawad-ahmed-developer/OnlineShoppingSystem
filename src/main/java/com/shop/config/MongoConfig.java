package com.shop.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class MongoConfig {

    private static MongoClient mongoClient;
    private static MongoDatabase database;

    // Private constructor — singleton
    private MongoConfig() {}

    public static MongoDatabase getDatabase() {
        if (database == null) {
            initialize();
        }
        return database;
    }

    private static void initialize() {
        try {
            Properties props = new Properties();
            InputStream input = MongoConfig.class
                    .getClassLoader()
                    .getResourceAsStream("config.properties");

            if (input == null) {
                throw new RuntimeException("config.properties not found in resources folder.");
            }

            props.load(input);

            String uri      = props.getProperty("mongodb.uri");
            String dbName   = props.getProperty("mongodb.database");

            mongoClient = MongoClients.create(uri);
            database    = mongoClient.getDatabase(dbName);

            System.out.println("✅ Connected to MongoDB Atlas: " + dbName);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties: " + e.getMessage(), e);
        }
    }

    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("🔌 MongoDB connection closed.");
        }
    }

    public static MongoClient getMongoClient() {
        if (mongoClient == null) initialize();
        return mongoClient;
    }
}