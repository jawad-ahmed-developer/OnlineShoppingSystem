package com.shop.model;

import org.bson.types.ObjectId;
import java.util.Date;

public class Review {

    private ObjectId id;
    private ObjectId userId;
    private ObjectId productId;
    private int      rating;     // 1–5
    private String   comment;
    private Date     createdAt;

    public Review() {}

    public Review(ObjectId userId, ObjectId productId, int rating, String comment) {
        this.userId    = userId;
        this.productId = productId;
        this.rating    = rating;
        this.comment   = comment;
        this.createdAt = new Date();
    }

    public ObjectId getId()                      { return id; }
    public void     setId(ObjectId id)           { this.id = id; }

    public ObjectId getUserId()                  { return userId; }
    public void     setUserId(ObjectId uid)      { this.userId = uid; }

    public ObjectId getProductId()               { return productId; }
    public void     setProductId(ObjectId pid)   { this.productId = pid; }

    public int  getRating()                      { return rating; }
    public void setRating(int rating)            { this.rating = rating; }

    public String getComment()                   { return comment; }
    public void   setComment(String comment)     { this.comment = comment; }

    public Date getCreatedAt()                   { return createdAt; }
    public void setCreatedAt(Date d)             { this.createdAt = d; }

    // Returns star string e.g. "★★★☆☆"
    public String getStarDisplay() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= rating ? "★" : "☆");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return getStarDisplay() + " — " + comment;
    }
}