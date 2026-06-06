package com.shop.model;

import org.bson.types.ObjectId;
import java.util.Date;

public class User {

    private ObjectId id;
    private String   name;
    private String   email;
    private String   password;
    private String   phone;
    private String   role;       // "customer" or "admin"
    private Address  address;
    private Date     createdAt;

    public User() {}

    public User(String name, String email, String password,
                String phone, String role, Address address) {
        this.name      = name;
        this.email     = email;
        this.password  = password;
        this.phone     = phone;
        this.role      = role;
        this.address   = address;
        this.createdAt = new Date();
    }

    // Getters & Setters
    public ObjectId getId()                  { return id; }
    public void     setId(ObjectId id)       { this.id = id; }

    public String getName()                  { return name; }
    public void   setName(String name)       { this.name = name; }

    public String getEmail()                 { return email; }
    public void   setEmail(String email)     { this.email = email; }

    public String getPassword()              { return password; }
    public void   setPassword(String p)      { this.password = p; }

    public String getPhone()                 { return phone; }
    public void   setPhone(String phone)     { this.phone = phone; }

    public String getRole()                  { return role; }
    public void   setRole(String role)       { this.role = role; }

    public Address getAddress()              { return address; }
    public void    setAddress(Address a)     { this.address = a; }

    public Date getCreatedAt()               { return createdAt; }
    public void setCreatedAt(Date d)         { this.createdAt = d; }

    @Override
    public String toString() {
        return name + " <" + email + "> [" + role + "]";
    }
}