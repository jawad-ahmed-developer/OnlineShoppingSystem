package com.shop.model;

import org.bson.types.ObjectId;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class Product {

    private ObjectId            id;
    private String              name;
    private String              description;
    private double              price;
    private int                 stock;
    private ObjectId            categoryId;
    private String              brand;
    private List<String>        tags;
    private Map<String, String> specifications;
    private Date                createdAt;

    public Product() {}

    public Product(String name, String description, double price,
                   int stock, ObjectId categoryId, String brand,
                   List<String> tags, Map<String, String> specifications) {
        this.name           = name;
        this.description    = description;
        this.price          = price;
        this.stock          = stock;
        this.categoryId     = categoryId;
        this.brand          = brand;
        this.tags           = tags;
        this.specifications = specifications;
        this.createdAt      = new Date();
    }

    public ObjectId getId()                               { return id; }
    public void     setId(ObjectId id)                   { this.id = id; }

    public String getName()                               { return name; }
    public void   setName(String name)                   { this.name = name; }

    public String getDescription()                        { return description; }
    public void   setDescription(String desc)            { this.description = desc; }

    public double getPrice()                              { return price; }
    public void   setPrice(double price)                 { this.price = price; }

    public int  getStock()                                { return stock; }
    public void setStock(int stock)                      { this.stock = stock; }

    public ObjectId getCategoryId()                       { return categoryId; }
    public void     setCategoryId(ObjectId categoryId)   { this.categoryId = categoryId; }

    public String getBrand()                              { return brand; }
    public void   setBrand(String brand)                 { this.brand = brand; }

    public List<String> getTags()                         { return tags; }
    public void         setTags(List<String> tags)       { this.tags = tags; }

    public Map<String, String> getSpecifications()        { return specifications; }
    public void setSpecifications(Map<String, String> s) { this.specifications = s; }

    public Date getCreatedAt()                            { return createdAt; }
    public void setCreatedAt(Date d)                     { this.createdAt = d; }

    @Override
    public String toString() {
        return name + " — $" + String.format("%.2f", price) + " (Stock: " + stock + ")";
    }
}