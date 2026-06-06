package com.shop.model;

import org.bson.types.ObjectId;

public class Category {

    private ObjectId id;
    private String   name;
    private String   description;

    public Category() {}

    public Category(String name, String description) {
        this.name        = name;
        this.description = description;
    }

    public ObjectId getId()                        { return id; }
    public void     setId(ObjectId id)             { this.id = id; }

    public String getName()                        { return name; }
    public void   setName(String name)             { this.name = name; }

    public String getDescription()                 { return description; }
    public void   setDescription(String desc)      { this.description = desc; }

    @Override
    public String toString() {
        return name;
    }
}