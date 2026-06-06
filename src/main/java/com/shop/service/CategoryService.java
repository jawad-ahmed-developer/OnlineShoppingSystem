package com.shop.service;

import com.shop.model.Category;
import com.shop.repository.CategoryRepository;
import org.bson.types.ObjectId;

import java.util.List;

public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService() {
        this.categoryRepository = new CategoryRepository();
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void addCategory(String name, String description) {
        validateNotBlank(name,        "Category Name");
        validateNotBlank(description, "Description");
        categoryRepository.insert(new Category(name.trim(), description.trim()));
    }

    // ─────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(String id) {
        validateNotBlank(id, "Category ID");
        return categoryRepository.findById(new ObjectId(id));
    }

    public Category getCategoryById(ObjectId id) {
        return categoryRepository.findById(id);
    }

    public List<Category> searchCategories(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return categoryRepository.findAll();
        }
        return categoryRepository.searchByName(keyword.trim());
    }

    // ─────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────
    public boolean updateCategory(Category category) {
        validateNotBlank(category.getName(),        "Category Name");
        validateNotBlank(category.getDescription(), "Description");
        return categoryRepository.update(category);
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean deleteCategory(String id) {
        validateNotBlank(id, "Category ID");
        return categoryRepository.delete(new ObjectId(id));
    }

    // ─────────────────────────────────────────
    // COUNT
    // ─────────────────────────────────────────
    public long getTotalCategories() {
        return categoryRepository.count();
    }

    // ─────────────────────────────────────────
    // HELPER
    // ─────────────────────────────────────────
    private void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}