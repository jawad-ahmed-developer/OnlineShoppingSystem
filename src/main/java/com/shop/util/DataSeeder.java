package com.shop.util;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.shop.config.MongoConfig;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.*;

public class DataSeeder {

    private final MongoDatabase db;

    // Keep track of inserted IDs for cross-collection references
    private final List<ObjectId> categoryIds = new ArrayList<>();
    private final List<ObjectId> productIds  = new ArrayList<>();
    private final List<ObjectId> userIds     = new ArrayList<>();
    private final List<ObjectId> orderIds    = new ArrayList<>();

    public DataSeeder() {
        this.db = MongoConfig.getDatabase();
    }

    // ─────────────────────────────────────────
    // MAIN SEED ENTRY POINT
    // ─────────────────────────────────────────
    public void seed() {
        System.out.println("🌱 Starting data seeding...");

        if (isAlreadySeeded()) {
            System.out.println(
                    "⚠️  Data already exists. Skipping seed.");
            return;
        }

        seedCategories();
        seedUsers();
        seedProducts();
        seedCarts();
        seedOrders();
        seedPayments();
        seedReviews();

        System.out.println("✅ Data seeding complete!");
        printSummary();
    }

    // ─────────────────────────────────────────
    // CHECK IF ALREADY SEEDED
    // ─────────────────────────────────────────
    private boolean isAlreadySeeded() {
        return db.getCollection("users")
                .countDocuments() > 0;
    }

    // ─────────────────────────────────────────
    // SEED CATEGORIES
    // ─────────────────────────────────────────
    private void seedCategories() {
        MongoCollection<Document> col =
                db.getCollection("categories");

        List<Document> categories = Arrays.asList(
                category("Electronics",
                        "Smartphones, laptops, tablets and accessories"),
                category("Clothing",
                        "Men and women fashion, casual and formal wear"),
                category("Home & Kitchen",
                        "Home appliances, kitchenware and furniture"),
                category("Books",
                        "Fiction, non-fiction, academic and children books"),
                category("Sports & Outdoors",
                        "Sports equipment, outdoor gear and fitness products"),
                category("Beauty & Health",
                        "Skincare, haircare, vitamins and wellness products")
        );

        col.insertMany(categories);
        categories.forEach(d -> categoryIds.add(d.getObjectId("_id")));
        System.out.println("  ✔ Categories seeded: " + categoryIds.size());
    }

    // ─────────────────────────────────────────
    // SEED USERS
    // ─────────────────────────────────────────
    private void seedUsers() {
        MongoCollection<Document> col =
                db.getCollection("users");

        List<Document> users = Arrays.asList(

                user("Ali Hassan", "ali@example.com",
                        "pass123", "0300-1234567", "admin",
                        "Lahore", "Main Boulevard", "54000"),

                user("Sara Khan", "sara@example.com",
                        "pass123", "0301-2345678", "customer",
                        "Karachi", "Clifton Block 5", "75600"),

                user("Ahmed Raza", "ahmed@example.com",
                        "pass123", "0302-3456789", "customer",
                        "Islamabad", "F-7 Markaz", "44000"),

                user("Fatima Malik", "fatima@example.com",
                        "pass123", "0303-4567890", "customer",
                        "Lahore", "Gulberg III", "54660"),

                user("Usman Tariq", "usman@example.com",
                        "pass123", "0304-5678901", "customer",
                        "Peshawar", "University Road", "25000"),

                user("Ayesha Noor", "ayesha@example.com",
                        "pass123", "0305-6789012", "customer",
                        "Multan", "Bosan Road", "60000"),

                user("Bilal Ahmed", "bilal@example.com",
                        "pass123", "0306-7890123", "customer",
                        "Rawalpindi", "Satellite Town", "46000"),

                user("Zara Sheikh", "zara@example.com",
                        "pass123", "0307-8901234", "customer",
                        "Karachi", "DHA Phase 6", "75500")
        );

        col.insertMany(users);
        users.forEach(d -> userIds.add(d.getObjectId("_id")));
        System.out.println("  ✔ Users seeded: " + userIds.size());
    }

    // ─────────────────────────────────────────
    // SEED PRODUCTS
    // ─────────────────────────────────────────
    private void seedProducts() {
        MongoCollection<Document> col =
                db.getCollection("products");

        // Electronics (index 0)
        ObjectId electronics   = categoryIds.get(0);
        // Clothing (index 1)
        ObjectId clothing      = categoryIds.get(1);
        // Home & Kitchen (index 2)
        ObjectId home          = categoryIds.get(2);
        // Books (index 3)
        ObjectId books         = categoryIds.get(3);
        // Sports (index 4)
        ObjectId sports        = categoryIds.get(4);
        // Beauty (index 5)
        ObjectId beauty        = categoryIds.get(5);

        List<Document> products = Arrays.asList(

                // ── Electronics ───────────────────
                product("Samsung Galaxy S24",
                        "Latest flagship smartphone with AI features",
                        289999.00, 45, electronics, "Samsung",
                        Arrays.asList("smartphone", "android", "5G", "flagship"),
                        specs("RAM", "12GB", "Storage", "256GB",
                                "Display", "6.7 inch AMOLED",
                                "Battery", "5000mAh", "Camera", "200MP")),

                product("iPhone 15 Pro",
                        "Apple's premium smartphone with titanium design",
                        349999.00, 30, electronics, "Apple",
                        Arrays.asList("smartphone", "ios", "5G", "premium"),
                        specs("RAM", "8GB", "Storage", "256GB",
                                "Display", "6.1 inch Super Retina",
                                "Chip", "A17 Pro", "Camera", "48MP")),

                product("Dell XPS 15 Laptop",
                        "High-performance laptop for professionals",
                        399999.00, 20, electronics, "Dell",
                        Arrays.asList("laptop", "windows", "professional"),
                        specs("Processor", "Intel i9-13900H",
                                "RAM", "32GB DDR5",
                                "Storage", "1TB SSD",
                                "Display", "15.6 inch OLED",
                                "Battery", "86WHr")),

                product("Sony WH-1000XM5",
                        "Industry-leading noise cancelling headphones",
                        89999.00, 60, electronics, "Sony",
                        Arrays.asList("headphones", "wireless",
                                "noise-cancelling", "audio"),
                        specs("Driver", "30mm",
                                "Battery Life", "30 hours",
                                "Connectivity", "Bluetooth 5.2",
                                "Weight", "250g")),

                product("iPad Pro 12.9",
                        "Professional tablet with M2 chip",
                        249999.00, 25, electronics, "Apple",
                        Arrays.asList("tablet", "ios", "m2", "professional"),
                        specs("Chip", "Apple M2",
                                "Display", "12.9 inch Liquid Retina XDR",
                                "Storage", "256GB",
                                "Battery", "40.88WHr")),

                // ── Clothing ──────────────────────
                product("Men's Casual Shirt",
                        "Cotton casual shirt for everyday wear",
                        2499.00, 150, clothing, "Bonanza",
                        Arrays.asList("shirt", "men", "casual", "cotton"),
                        specs("Material", "100% Cotton",
                                "Fit", "Regular",
                                "Sizes", "S, M, L, XL, XXL")),

                product("Women's Lawn Suit",
                        "Premium 3-piece embroidered lawn suit",
                        8500.00, 80, clothing, "Gul Ahmed",
                        Arrays.asList("suit", "women", "lawn", "embroidered"),
                        specs("Fabric", "Lawn",
                                "Pieces", "3-piece",
                                "Work", "Embroidered")),

                product("Denim Jeans",
                        "Classic fit denim jeans for men",
                        3999.00, 100, clothing, "Levi's",
                        Arrays.asList("jeans", "denim", "men", "casual"),
                        specs("Material", "98% Cotton, 2% Elastane",
                                "Fit", "Classic",
                                "Sizes", "28-40")),

                // ── Home & Kitchen ─────────────────
                product("Dawlance Refrigerator",
                        "Energy efficient double door refrigerator",
                        89999.00, 15, home, "Dawlance",
                        Arrays.asList("refrigerator", "appliance",
                                "energy-efficient"),
                        specs("Capacity", "15 CFT",
                                "Energy Class", "A++",
                                "Compressor", "Inverter",
                                "Color", "Chrome Silver")),

                product("Haier Air Conditioner 1.5 Ton",
                        "Fast cooling inverter AC for medium rooms",
                        109999.00, 12, home, "Haier",
                        Arrays.asList("AC", "inverter",
                                "cooling", "appliance"),
                        specs("Capacity", "1.5 Ton",
                                "Type", "Split Inverter",
                                "Energy Rating", "5 Star",
                                "Refrigerant", "R32")),

                product("Prestige Pressure Cooker",
                        "Stainless steel pressure cooker 5 litre",
                        4500.00, 70, home, "Prestige",
                        Arrays.asList("cooker", "kitchen",
                                "stainless-steel"),
                        specs("Capacity", "5 Litre",
                                "Material", "Stainless Steel",
                                "Warranty", "5 years")),

                // ── Books ─────────────────────────
                product("Clean Code",
                        "A handbook of agile software craftsmanship",
                        3500.00, 40, books, "Prentice Hall",
                        Arrays.asList("programming", "software",
                                "agile", "clean-code"),
                        specs("Author", "Robert C. Martin",
                                "Pages", "431",
                                "Language", "English",
                                "Edition", "1st")),

                product("Atomic Habits",
                        "Tiny changes, remarkable results",
                        2200.00, 55, books, "Penguin",
                        Arrays.asList("self-help", "habits",
                                "productivity", "bestseller"),
                        specs("Author", "James Clear",
                                "Pages", "319",
                                "Language", "English")),

                // ── Sports ────────────────────────
                product("Cricket Bat Tape Ball",
                        "Professional hardball cricket bat",
                        5500.00, 35, sports, "Ihsan Sports",
                        Arrays.asList("cricket", "bat",
                                "sports", "hardball"),
                        specs("Wood", "English Willow",
                                "Weight", "1150-1180g",
                                "Size", "Full")),

                product("Treadmill T500",
                        "Electric treadmill for home gym",
                        85000.00, 8, sports, "NordicTrack",
                        Arrays.asList("treadmill", "fitness",
                                "gym", "cardio"),
                        specs("Motor", "2.5 CHP",
                                "Speed", "0.8-20 km/h",
                                "Max Weight", "150kg",
                                "Display", "7 inch LCD")),

                // ── Beauty ────────────────────────
                product("Neutrogena Moisturizer",
                        "Hydrating face moisturizer with SPF 15",
                        1800.00, 90, beauty, "Neutrogena",
                        Arrays.asList("skincare", "moisturizer",
                                "SPF", "face-care"),
                        specs("Volume", "100ml",
                                "SPF", "15",
                                "Skin Type", "All",
                                "Key Ingredient", "Hyaluronic Acid")),

                product("TRESemmé Shampoo",
                        "Professional salon-quality shampoo",
                        850.00, 120, beauty, "TRESemmé",
                        Arrays.asList("haircare", "shampoo",
                                "salon", "keratin"),
                        specs("Volume", "400ml",
                                "Hair Type", "All",
                                "Key Ingredient", "Keratin Smooth"))
        );

        col.insertMany(products);
        products.forEach(d -> productIds.add(d.getObjectId("_id")));
        System.out.println("  ✔ Products seeded: " + productIds.size());
    }

    // ─────────────────────────────────────────
    // SEED CARTS
    // ─────────────────────────────────────────
    private void seedCarts() {
        MongoCollection<Document> col =
                db.getCollection("carts");

        // Cart for user[1] — Sara
        Document cart1Items1 = cartItem(
                productIds.get(0),
                "Samsung Galaxy S24", 289999.00, 1);
        Document cart1Items2 = cartItem(
                productIds.get(3),
                "Sony WH-1000XM5", 89999.00, 1);

        Document cart1 = new Document("userId", userIds.get(1))
                .append("items", Arrays.asList(cart1Items1, cart1Items2))
                .append("totalAmount", 379998.00);

        // Cart for user[2] — Ahmed
        Document cart2Items1 = cartItem(
                productIds.get(11),
                "Clean Code", 3500.00, 2);
        Document cart2Items2 = cartItem(
                productIds.get(12),
                "Atomic Habits", 2200.00, 1);

        Document cart2 = new Document("userId", userIds.get(2))
                .append("items", Arrays.asList(cart2Items1, cart2Items2))
                .append("totalAmount", 9200.00);

        // Cart for user[3] — Fatima
        Document cart3Items1 = cartItem(
                productIds.get(6),
                "Women's Lawn Suit", 8500.00, 2);

        Document cart3 = new Document("userId", userIds.get(3))
                .append("items", Collections.singletonList(cart3Items1))
                .append("totalAmount", 17000.00);

        col.insertMany(Arrays.asList(cart1, cart2, cart3));
        System.out.println("  ✔ Carts seeded: 3");
    }

    // ─────────────────────────────────────────
    // SEED ORDERS
    // ─────────────────────────────────────────
    private void seedOrders() {
        MongoCollection<Document> col =
                db.getCollection("orders");

        String[] statuses = {
                "Delivered", "Delivered", "Shipped",
                "Processing", "Pending", "Cancelled",
                "Delivered", "Shipped"
        };

        List<Document> orders = new ArrayList<>();

        // Order 1 — Sara buys Galaxy S24
        orders.add(order(
                userIds.get(1),
                Arrays.asList(
                        orderItem(productIds.get(0),
                                "Samsung Galaxy S24", 289999.00, 1)
                ),
                "Karachi", "Clifton Block 5",
                289999.00, statuses[0],
                daysAgo(30)));

        // Order 2 — Ahmed buys Laptop + Books
        orders.add(order(
                userIds.get(2),
                Arrays.asList(
                        orderItem(productIds.get(2),
                                "Dell XPS 15 Laptop", 399999.00, 1),
                        orderItem(productIds.get(11),
                                "Clean Code", 3500.00, 1)
                ),
                "Islamabad", "F-7 Markaz",
                403499.00, statuses[1],
                daysAgo(25)));

        // Order 3 — Fatima buys Lawn Suit
        orders.add(order(
                userIds.get(3),
                Arrays.asList(
                        orderItem(productIds.get(6),
                                "Women's Lawn Suit", 8500.00, 2)
                ),
                "Lahore", "Gulberg III",
                17000.00, statuses[2],
                daysAgo(20)));

        // Order 4 — Usman buys Cricket Bat + Treadmill
        orders.add(order(
                userIds.get(4),
                Arrays.asList(
                        orderItem(productIds.get(13),
                                "Cricket Bat Tape Ball", 5500.00, 2),
                        orderItem(productIds.get(14),
                                "Treadmill T500", 85000.00, 1)
                ),
                "Peshawar", "University Road",
                96000.00, statuses[3],
                daysAgo(15)));

        // Order 5 — Ayesha buys Beauty products
        orders.add(order(
                userIds.get(5),
                Arrays.asList(
                        orderItem(productIds.get(15),
                                "Neutrogena Moisturizer", 1800.00, 3),
                        orderItem(productIds.get(16),
                                "TRESemmé Shampoo", 850.00, 2)
                ),
                "Multan", "Bosan Road",
                7100.00, statuses[4],
                daysAgo(10)));

        // Order 6 — Bilal cancelled
        orders.add(order(
                userIds.get(6),
                Arrays.asList(
                        orderItem(productIds.get(1),
                                "iPhone 15 Pro", 349999.00, 1)
                ),
                "Rawalpindi", "Satellite Town",
                349999.00, statuses[5],
                daysAgo(8)));

        // Order 7 — Zara buys Headphones + iPad
        orders.add(order(
                userIds.get(7),
                Arrays.asList(
                        orderItem(productIds.get(3),
                                "Sony WH-1000XM5", 89999.00, 1),
                        orderItem(productIds.get(4),
                                "iPad Pro 12.9", 249999.00, 1)
                ),
                "Karachi", "DHA Phase 6",
                339998.00, statuses[6],
                daysAgo(5)));

        // Order 8 — Sara buys Fridge
        orders.add(order(
                userIds.get(1),
                Arrays.asList(
                        orderItem(productIds.get(8),
                                "Dawlance Refrigerator", 89999.00, 1)
                ),
                "Karachi", "Clifton Block 5",
                89999.00, statuses[7],
                daysAgo(2)));

        col.insertMany(orders);
        orders.forEach(d -> orderIds.add(d.getObjectId("_id")));
        System.out.println("  ✔ Orders seeded: " + orderIds.size());
    }

    // ─────────────────────────────────────────
    // SEED PAYMENTS
    // ─────────────────────────────────────────
    private void seedPayments() {
        MongoCollection<Document> col =
                db.getCollection("payments");

        String[] methods = {
                "EasyPaisa", "CreditCard", "JazzCash",
                "CashOnDelivery", "DebitCard",
                "CreditCard", "EasyPaisa", "JazzCash"
        };
        String[] statuses = {
                "Paid", "Paid", "Paid",
                "Pending", "Pending",
                "Refunded", "Paid", "Paid"
        };
        double[] amounts = {
                289999.00, 403499.00, 17000.00,
                96000.00,  7100.00,   349999.00,
                339998.00, 89999.00
        };

        List<Document> payments = new ArrayList<>();
        for (int i = 0; i < orderIds.size(); i++) {
            payments.add(new Document("orderId",
                    orderIds.get(i))
                    .append("amount",          amounts[i])
                    .append("paymentMethod",   methods[i])
                    .append("paymentStatus",   statuses[i])
                    .append("transactionDate", daysAgo(
                            orderIds.size() - i)));
        }

        col.insertMany(payments);
        System.out.println("  ✔ Payments seeded: "
                + payments.size());
    }

    // ─────────────────────────────────────────
    // SEED REVIEWS
    // ─────────────────────────────────────────
    private void seedReviews() {
        MongoCollection<Document> col =
                db.getCollection("reviews");

        List<Document> reviews = Arrays.asList(

                review(userIds.get(1), productIds.get(0),
                        5, "Amazing phone! Camera quality is outstanding. "
                                + "Very happy with my purchase.",
                        daysAgo(25)),

                review(userIds.get(2), productIds.get(2),
                        5, "Best laptop I've ever owned. "
                                + "Fast, sleek and the OLED display is gorgeous.",
                        daysAgo(20)),

                review(userIds.get(3), productIds.get(6),
                        4, "Beautiful fabric and great stitching. "
                                + "Colour is exactly as shown in pictures.",
                        daysAgo(16)),

                review(userIds.get(4), productIds.get(13),
                        4, "Excellent bat, great pickup and balance. "
                                + "Edges are solid too.",
                        daysAgo(12)),

                review(userIds.get(5), productIds.get(15),
                        5, "My skin feels so soft after using this. "
                                + "SPF protection is a great bonus.",
                        daysAgo(8)),

                review(userIds.get(7), productIds.get(3),
                        5, "Best noise cancelling headphones I've tried. "
                                + "Worth every rupee.",
                        daysAgo(4)),

                review(userIds.get(7), productIds.get(4),
                        4, "Great tablet, M2 chip is blazing fast. "
                                + "Battery life could be better.",
                        daysAgo(3)),

                review(userIds.get(1), productIds.get(8),
                        3, "Refrigerator is decent but cooling takes "
                                + "a while. Expected better for the price.",
                        daysAgo(1)),

                review(userIds.get(2), productIds.get(11),
                        5, "A must-read for every developer. "
                                + "Changed how I write code completely.",
                        daysAgo(18)),

                review(userIds.get(6), productIds.get(1),
                        2, "Returned the phone. Had a screen defect. "
                                + "Customer service was not helpful.",
                        daysAgo(6))
        );

        col.insertMany(reviews);
        System.out.println("  ✔ Reviews seeded: "
                + reviews.size());
    }

    // ─────────────────────────────────────────
    // PRINT SUMMARY
    // ─────────────────────────────────────────
    private void printSummary() {
        System.out.println("\n📊 Seeded Data Summary:");
        System.out.println("   Categories : "
                + db.getCollection("categories").countDocuments());
        System.out.println("   Users      : "
                + db.getCollection("users").countDocuments());
        System.out.println("   Products   : "
                + db.getCollection("products").countDocuments());
        System.out.println("   Carts      : "
                + db.getCollection("carts").countDocuments());
        System.out.println("   Orders     : "
                + db.getCollection("orders").countDocuments());
        System.out.println("   Payments   : "
                + db.getCollection("payments").countDocuments());
        System.out.println("   Reviews    : "
                + db.getCollection("reviews").countDocuments());
    }

    // ─────────────────────────────────────────
    // DOCUMENT BUILDER HELPERS
    // ─────────────────────────────────────────
    private Document category(String name, String description) {
        return new Document("name",        name)
                .append("description", description);
    }

    private Document user(String name, String email,
                          String password, String phone,
                          String role, String city,
                          String street, String zipCode) {
        Document address = new Document("city",    city)
                .append("street",  street)
                .append("zipCode", zipCode);
        return new Document("name",      name)
                .append("email",     email)
                .append("password",  password)
                .append("phone",     phone)
                .append("role",      role)
                .append("address",   address)
                .append("createdAt", new Date());
    }

    private Document product(String name, String description,
                             double price, int stock,
                             ObjectId categoryId, String brand,
                             List<String> tags,
                             Document specifications) {
        return new Document("name",           name)
                .append("description",    description)
                .append("price",          price)
                .append("stock",          stock)
                .append("categoryId",     categoryId)
                .append("brand",          brand)
                .append("tags",           tags)
                .append("specifications", specifications)
                .append("createdAt",      new Date());
    }

    private Document specs(String... keyValues) {
        Document doc = new Document();
        for (int i = 0; i < keyValues.length - 1; i += 2) {
            doc.append(keyValues[i], keyValues[i + 1]);
        }
        return doc;
    }

    private Document cartItem(ObjectId productId,
                              String name, double price,
                              int quantity) {
        return new Document("productId", productId)
                .append("name",      name)
                .append("price",     price)
                .append("quantity",  quantity);
    }

    private Document order(ObjectId userId,
                           List<Document> products,
                           String city, String street,
                           double totalAmount,
                           String status, Date orderedAt) {
        Document shipping = new Document("city",   city)
                .append("street", street);
        return new Document("userId",          userId)
                .append("products",        products)
                .append("shippingAddress", shipping)
                .append("status",          status)
                .append("totalAmount",     totalAmount)
                .append("orderedAt",       orderedAt);
    }

    private Document orderItem(ObjectId productId,
                               String name, double price,
                               int quantity) {
        return new Document("productId", productId)
                .append("name",      name)
                .append("price",     price)
                .append("quantity",  quantity);
    }

    private Document review(ObjectId userId,
                            ObjectId productId,
                            int rating, String comment,
                            Date createdAt) {
        return new Document("userId",    userId)
                .append("productId", productId)
                .append("rating",    rating)
                .append("comment",   comment)
                .append("createdAt", createdAt);
    }

    // Date helper — N days ago
    private Date daysAgo(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return cal.getTime();
    }
}