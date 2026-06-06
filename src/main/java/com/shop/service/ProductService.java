package com.shop.service;

import com.shop.model.Product;
import com.shop.repository.ProductRepository;
import org.bson.types.ObjectId;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService() {
        this.productRepository = new ProductRepository();
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void addProduct(String name, String description, double price,
                           int stock, String categoryId, String brand,
                           String tagsRaw, String specsRaw) {

        validateNotBlank(name,        "Product Name");
        validateNotBlank(description, "Description");
        validateNotBlank(brand,       "Brand");
        validateNotBlank(categoryId,  "Category");

        if (price < 0)  throw new IllegalArgumentException("Price cannot be negative.");
        if (stock < 0)  throw new IllegalArgumentException("Stock cannot be negative.");

        List<String> tags = parseTags(tagsRaw);
        Map<String, String> specs = parseSpecs(specsRaw);

        Product product = new Product(
                name.trim(), description.trim(), price, stock,
                new ObjectId(categoryId), brand.trim(), tags, specs
        );
        productRepository.insert(product);
    }

    // ─────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(String id) {
        validateNotBlank(id, "Product ID");
        return productRepository.findById(new ObjectId(id));
    }

    public Product getProductById(ObjectId id) {
        return productRepository.findById(id);
    }

    public List<Product> getProductsByCategory(String categoryId) {
        validateNotBlank(categoryId, "Category ID");
        return productRepository.findByCategoryId(new ObjectId(categoryId));
    }

    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return productRepository.findAll();
        }
        return productRepository.searchByName(keyword.trim());
    }

    // ─────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────
    public boolean updateProduct(Product product) {
        validateNotBlank(product.getName(),        "Product Name");
        validateNotBlank(product.getDescription(), "Description");
        validateNotBlank(product.getBrand(),       "Brand");

        if (product.getPrice() < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (product.getStock() < 0) throw new IllegalArgumentException("Stock cannot be negative.");

        return productRepository.update(product);
    }

    public boolean updateStock(String id, int newStock) {
        if (newStock < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        return productRepository.updateStock(new ObjectId(id), newStock);
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean deleteProduct(String id) {
        validateNotBlank(id, "Product ID");
        return productRepository.delete(new ObjectId(id));
    }

    // ─────────────────────────────────────────
    // COUNT
    // ─────────────────────────────────────────
    public long getTotalProducts() {
        return productRepository.count();
    }

    // ─────────────────────────────────────────
    // HELPERS — parse UI text inputs
    // ─────────────────────────────────────────

    // Tags input format: "electronics, mobile, android"
    public List<String> parseTags(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    // Specs input format: "RAM:8GB, Storage:256GB, Color:Black"
    public Map<String, String> parseSpecs(String raw) {
        Map<String, String> specs = new HashMap<>();
        if (raw == null || raw.isBlank()) return specs;
        for (String pair : raw.split(",")) {
            String[] kv = pair.split(":", 2);
            if (kv.length == 2) {
                specs.put(kv[0].trim(), kv[1].trim());
            }
        }
        return specs;
    }

    // Convert specs map back to display string for UI
    public String specsToString(Map<String, String> specs) {
        if (specs == null || specs.isEmpty()) return "";
        return specs.entrySet().stream()
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(Collectors.joining(", "));
    }

    // Convert tags list back to display string for UI
    public String tagsToString(List<String> tags) {
        if (tags == null || tags.isEmpty()) return "";
        return String.join(", ", tags);
    }

    private void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}