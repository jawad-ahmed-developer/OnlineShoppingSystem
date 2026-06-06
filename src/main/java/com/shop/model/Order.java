package com.shop.model;

import org.bson.types.ObjectId;
import java.util.Date;
import java.util.List;

public class Order {

    // Allowed status values matching MongoDB schema enum
    public static final String STATUS_PENDING    = "Pending";
    public static final String STATUS_PROCESSING = "Processing";
    public static final String STATUS_SHIPPED    = "Shipped";
    public static final String STATUS_DELIVERED  = "Delivered";
    public static final String STATUS_CANCELLED  = "Cancelled";

    private ObjectId        id;
    private ObjectId        userId;
    private List<OrderItem> products;      // embedded array
    private Address         shippingAddress; // embedded object (city + street only)
    private String          status;
    private double          totalAmount;
    private Date            orderedAt;

    public Order() {}

    public Order(ObjectId userId, List<OrderItem> products,
                 Address shippingAddress, double totalAmount) {
        this.userId          = userId;
        this.products        = products;
        this.shippingAddress = shippingAddress;
        this.status          = STATUS_PENDING;
        this.totalAmount     = totalAmount;
        this.orderedAt       = new Date();
    }

    public ObjectId getId()                              { return id; }
    public void     setId(ObjectId id)                  { this.id = id; }

    public ObjectId getUserId()                          { return userId; }
    public void     setUserId(ObjectId userId)          { this.userId = userId; }

    public List<OrderItem> getProducts()                 { return products; }
    public void            setProducts(List<OrderItem> p){ this.products = p; }

    public Address getShippingAddress()                  { return shippingAddress; }
    public void    setShippingAddress(Address a)        { this.shippingAddress = a; }

    public String getStatus()                            { return status; }
    public void   setStatus(String status)              { this.status = status; }

    public double getTotalAmount()                       { return totalAmount; }
    public void   setTotalAmount(double total)          { this.totalAmount = total; }

    public Date getOrderedAt()                           { return orderedAt; }
    public void setOrderedAt(Date d)                    { this.orderedAt = d; }

    @Override
    public String toString() {
        return "Order[" + id + "] $" + String.format("%.2f", totalAmount)
                + " — " + status;
    }
}