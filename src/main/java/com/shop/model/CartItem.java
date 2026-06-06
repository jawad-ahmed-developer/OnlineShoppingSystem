package com.shop.model;

import org.bson.types.ObjectId;

public class CartItem {

    private ObjectId productId;
    private String   name;
    private double   price;
    private int      quantity;

    public CartItem() {}

    public CartItem(ObjectId productId, String name, double price, int quantity) {
        this.productId = productId;
        this.name      = name;
        this.price     = price;
        this.quantity  = quantity;
    }

    public ObjectId getProductId()               { return productId; }
    public void     setProductId(ObjectId pid)   { this.productId = pid; }

    public String getName()                      { return name; }
    public void   setName(String name)           { this.name = name; }

    public double getPrice()                     { return price; }
    public void   setPrice(double price)         { this.price = price; }

    public int  getQuantity()                    { return quantity; }
    public void setQuantity(int quantity)        { this.quantity = quantity; }

    public double getSubtotal() {
        return price * quantity;
    }

    @Override
    public String toString() {
        return name + " x" + quantity + " = $" + String.format("%.2f", getSubtotal());
    }
}