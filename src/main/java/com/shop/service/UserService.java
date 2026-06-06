package com.shop.service;

import com.shop.model.Address;
import com.shop.model.User;
import com.shop.repository.UserRepository;

import java.util.List;

public class UserService {

    private final UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    // ─────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────
    public void addUser(String name, String email, String password,
                        String phone, String role,
                        String city, String street, String zipCode) {

        validateNotBlank(name,     "Name");
        validateNotBlank(email,    "Email");
        validateNotBlank(password, "Password");
        validateNotBlank(phone,    "Phone");
        validateNotBlank(city,     "City");
        validateNotBlank(street,   "Street");
        validateNotBlank(zipCode,  "Zip Code");

        if (!role.equals("customer") && !role.equals("admin")) {
            throw new IllegalArgumentException("Role must be 'customer' or 'admin'.");
        }

        if (userRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("A user with this email already exists.");
        }

        Address address = new Address(city.trim(), street.trim(), zipCode.trim());
        User user = new User(
                name.trim(), email.trim(), password,
                phone.trim(), role, address
        );
        userRepository.insert(user);
    }

    // ─────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(String id) {
        validateNotBlank(id, "User ID");
        return userRepository.findById(new org.bson.types.ObjectId(id));
    }

    public User getUserByEmail(String email) {
        validateNotBlank(email, "Email");
        return userRepository.findByEmail(email);
    }

    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return userRepository.findAll();
        }
        return userRepository.searchByName(keyword.trim());
    }

    // ─────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────
    public boolean updateUser(User user) {
        validateNotBlank(user.getName(),  "Name");
        validateNotBlank(user.getEmail(), "Email");
        validateNotBlank(user.getPhone(), "Phone");

        if (user.getAddress() == null) {
            throw new IllegalArgumentException("Address cannot be null.");
        }
        validateNotBlank(user.getAddress().getCity(),    "City");
        validateNotBlank(user.getAddress().getStreet(),  "Street");
        validateNotBlank(user.getAddress().getZipCode(), "Zip Code");

        return userRepository.update(user);
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean deleteUser(String id) {
        validateNotBlank(id, "User ID");
        return userRepository.delete(new org.bson.types.ObjectId(id));
    }

    // ─────────────────────────────────────────
    // COUNT
    // ─────────────────────────────────────────
    public long getTotalUsers() {
        return userRepository.count();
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