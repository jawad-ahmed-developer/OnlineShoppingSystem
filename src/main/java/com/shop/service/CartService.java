package com.shop.service;

import com.shop.model.Cart;
import com.shop.model.CartItem;
import com.shop.model.Product;
import com.shop.repository.CartRepository;
import com.shop.repository.ProductRepository;
import org.bson.types.ObjectId;

import java.util.List;

public class CartService {

    private final CartRepository    cartRepository;
    private final ProductRepository productRepository;

    public CartService() {
        this.cartRepository    = new CartRepository();
        this.productRepository = new ProductRepository();
    }

    // ─────────────────────────────────────────
    // CREATE — new empty cart for user
    // ─────────────────────────────────────────
    public Cart createCart(String userId) {
        validateNotBlank(userId, "User ID");
        ObjectId uid = new ObjectId(userId);

        // One cart per user — return existing if found
        Cart existing = cartRepository.findByUserId(uid);
        if (existing != null) return existing;

        Cart cart = new Cart(uid);
        cartRepository.insert(cart);
        return cart;
    }

    // ─────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────
    public List<Cart> getAllCarts() {
        return cartRepository.findAll();
    }

    public Cart getCartByUserId(String userId) {
        validateNotBlank(userId, "User ID");
        return cartRepository.findByUserId(new ObjectId(userId));
    }

    public Cart getCartById(String id) {
        validateNotBlank(id, "Cart ID");
        return cartRepository.findById(new ObjectId(id));
    }

    // ─────────────────────────────────────────
    // ADD ITEM to cart
    // ─────────────────────────────────────────
    public Cart addItem(String cartId, String productId, int quantity) {
        validateNotBlank(cartId,    "Cart ID");
        validateNotBlank(productId, "Product ID");

        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }

        Cart cart = cartRepository.findById(new ObjectId(cartId));
        if (cart == null) {
            throw new IllegalArgumentException("Cart not found.");
        }

        Product product = productRepository.findById(new ObjectId(productId));
        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        if (product.getStock() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available: " + product.getStock());
        }

        // Check if item already exists → update quantity
        boolean found = false;
        for (CartItem item : cart.getItems()) {
            if (item.getProductId().equals(new ObjectId(productId))) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }

        if (!found) {
            cart.addItem(new CartItem(
                    new ObjectId(productId),
                    product.getName(),
                    product.getPrice(),
                    quantity
            ));
        }

        cart.recalculateTotal();
        cartRepository.save(cart);
        return cart;
    }

    // ─────────────────────────────────────────
    // REMOVE ITEM from cart
    // ─────────────────────────────────────────
    public Cart removeItem(String cartId, String productId) {
        validateNotBlank(cartId,    "Cart ID");
        validateNotBlank(productId, "Product ID");

        Cart cart = cartRepository.findById(new ObjectId(cartId));
        if (cart == null) throw new IllegalArgumentException("Cart not found.");

        cart.removeItem(new ObjectId(productId));
        cartRepository.save(cart);
        return cart;
    }

    // ─────────────────────────────────────────
    // CLEAR CART (after checkout)
    // ─────────────────────────────────────────
    public void clearCart(String cartId) {
        validateNotBlank(cartId, "Cart ID");
        Cart cart = cartRepository.findById(new ObjectId(cartId));
        if (cart != null) {
            cart.getItems().clear();
            cart.setTotalAmount(0.0);
            cartRepository.save(cart);
        }
    }

    // ─────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────
    public boolean deleteCart(String id) {
        validateNotBlank(id, "Cart ID");
        return cartRepository.delete(new ObjectId(id));
    }

    // ─────────────────────────────────────────
    // COUNT
    // ─────────────────────────────────────────
    public long getTotalCarts() {
        return cartRepository.count();
    }

    private void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }
}