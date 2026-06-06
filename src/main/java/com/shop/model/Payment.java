package com.shop.model;

import org.bson.types.ObjectId;
import java.util.Date;

public class Payment {

    // Allowed method values matching MongoDB schema enum
    public static final String METHOD_COD         = "CashOnDelivery";
    public static final String METHOD_CREDIT      = "CreditCard";
    public static final String METHOD_DEBIT       = "DebitCard";
    public static final String METHOD_EASYPAISA   = "EasyPaisa";
    public static final String METHOD_JAZZCASH    = "JazzCash";

    // Allowed status values matching MongoDB schema enum
    public static final String STATUS_PENDING     = "Pending";
    public static final String STATUS_PAID        = "Paid";
    public static final String STATUS_FAILED      = "Failed";
    public static final String STATUS_REFUNDED    = "Refunded";

    private ObjectId id;
    private ObjectId orderId;
    private double   amount;
    private String   paymentMethod;
    private String   paymentStatus;
    private Date     transactionDate;

    public Payment() {}

    public Payment(ObjectId orderId, double amount,
                   String paymentMethod, String paymentStatus) {
        this.orderId         = orderId;
        this.amount          = amount;
        this.paymentMethod   = paymentMethod;
        this.paymentStatus   = paymentStatus;
        this.transactionDate = new Date();
    }

    public ObjectId getId()                            { return id; }
    public void     setId(ObjectId id)                { this.id = id; }

    public ObjectId getOrderId()                       { return orderId; }
    public void     setOrderId(ObjectId orderId)      { this.orderId = orderId; }

    public double getAmount()                          { return amount; }
    public void   setAmount(double amount)            { this.amount = amount; }

    public String getPaymentMethod()                   { return paymentMethod; }
    public void   setPaymentMethod(String method)     { this.paymentMethod = method; }

    public String getPaymentStatus()                   { return paymentStatus; }
    public void   setPaymentStatus(String status)     { this.paymentStatus = status; }

    public Date getTransactionDate()                   { return transactionDate; }
    public void setTransactionDate(Date d)            { this.transactionDate = d; }

    @Override
    public String toString() {
        return paymentMethod + " — $" + String.format("%.2f", amount)
                + " [" + paymentStatus + "]";
    }
}