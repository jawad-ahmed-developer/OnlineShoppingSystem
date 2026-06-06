package com.shop.model;

import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.List;

public class Cart {

    private ObjectId       id;
    private ObjectId       userId;
    private List<CartItem> items;
    private double         totalAmount;

    public Cart() {
        this.items = new ArrayList<>();
    }

    public Cart(ObjectId userId) {
        this.userId      = userId;
        this.items       = new ArrayList<>();
        this.totalAmount = 0.0;
    }

    public ObjectId getId()                        { return id; }
    public void     setId(ObjectId id)             { this.id = id; }

    public ObjectId getUserId()                    { return userId; }
    public void     setUserId(ObjectId userId)     { this.userId = userId; }

    public List<CartItem> getItems()               { return items; }
    public void           setItems(List<CartItem> items) { this.items = items; }

    public double getTotalAmount()                 { return totalAmount; }
    public void   setTotalAmount(double total)     { this.totalAmount = total; }

    // Recalculates totalAmount from current items
    public void recalculateTotal() {
        this.totalAmount = items.stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }

    public void addItem(CartItem item) {
        items.add(item);
        recalculateTotal();
    }

    public void removeItem(ObjectId productId) {
        items.removeIf(i -> i.getProductId().equals(productId));
        recalculateTotal();
    }

    @Override
    public String toString() {
        return "Cart[userId=" + userId + ", items=" + items.size()
                + ", total=$" + String.format("%.2f", totalAmount) + "]";
    }
}