# 🛍️ Online Shopping Management System

A full-stack desktop application built with **Java Swing** and **MongoDB Atlas**, demonstrating core database systems concepts through a realistic e-commerce management platform.

> Built as a university Database Systems project — covers CRUD, indexing, aggregation pipelines, embedded documents, references, and transactions.

---

## ✨ Features

- **Dashboard** — Live statistics with aggregation-powered analytics
- **User Management** — Full CRUD with role-based profiles (admin / customer)
- **Product & Category Management** — Inventory tracking with tags and specifications
- **Cart Management** — Per-user cart with real-time total calculation
- **Order Management** — Order lifecycle with status transitions and cart-to-order flow
- **Payment Management** — Payment tracking with bidirectional order-payment sync
- **Review System** — Verified purchase reviews (delivered orders only)
- **Reports & Analytics** — 6 aggregation pipelines with KPI dashboard
- **Login Screen** — Session-based authentication with role display

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 23 |
| UI Framework | Java Swing |
| Database | MongoDB Atlas (M0 Free Tier) |
| Driver | MongoDB Java Driver 5.1.0 |
| Build Tool | Maven |
| IDE | IntelliJ IDEA Community 2025 |

---

## 📁 Project Structure

src/main/java/com/shop/
├── config/          # MongoDB connection (singleton)

├── model/           # POJO classes matching Atlas schema

├── repository/      # Raw MongoDB operations per collection

├── service/         # Business logic and validation

├── ui/              # Swing panels and MainFrame
│   └── dialogs/     # Add/Edit modal dialogs

└── util/            # UIConstants, UIUtils, DataSeeder

---

## 🗄️ MongoDB Concepts Demonstrated

| Concept | Implementation |
|---|---|
| **CRUD Operations** | All 7 collections — users, categories, products, carts, orders, reviews, payments |
| **Embedded Documents** | `address` in User, `items[]` in Cart, `products[]` in Order, `specifications` in Product |
| **References** | `categoryId`, `userId`, `productId`, `orderId` across collections |
| **Indexes** | `users.email` (unique), `products.name`, `products.categoryId`, `orders.userId`, `reviews.productId`, `payments.orderId` |
| **Aggregation** | `$group`, `$lookup`, `$unwind`, `$match`, `$sort`, `$project`, `$limit` |
| **Transactions** | Checkout flow — order creation + stock reduction + payment creation |
| **Schema Validation** | JSON Schema validators with `bsonType`, `enum`, `minimum` constraints |

---

## 📊 Aggregation Pipelines

| Report | Pipeline Stages |
|---|---|
| Revenue by Status | `$group` → `$sort` |
| Orders per Customer | `$group` → `$lookup` → `$unwind` → `$project` |
| Average Product Ratings | `$group` → `$lookup` → `$avg` → `$round` |
| Top 10 Selling Products | `$match` → `$unwind` → `$group` → `$sort` → `$limit` |
| Orders with Customer Info | `$lookup` → `$unwind` → `$project` → `$sort` |
| Reviews with Full Details | `$lookup` × 2 → `$unwind` × 2 → `$project` |

---

## 🚀 Getting Started

### Prerequisites

- Java JDK 23
- Maven
- MongoDB Atlas account (free M0 tier)
- IntelliJ IDEA Community Edition

### Setup

**1. Clone the repository**

```bash
git clone https://github.com/your-username/OnlineShoppingSystem.git
cd OnlineShoppingSystem
```

**2. Configure MongoDB Atlas**

Create `src/main/resources/config.properties`:

```properties
mongodb.uri=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/?retryWrites=true&w=majority
mongodb.database=OnlineShoppingDB
```

**3. Run the database schema setup**

Execute the collection and index creation scripts from `database/schema.js` in MongoDB Atlas Shell or Compass.

**4. Build and run**

```bash
mvn clean install
mvn exec:java -Dexec.mainClass="com.shop.Main"
```

Or run `Main.java` directly from IntelliJ.

**5. Seed sample data**

On first launch the app will prompt to load sample data automatically. Alternatively click **🌱 Seed Sample Data** in the sidebar.

### Demo Credentials

| Role | Email | Password |
|---|---|---|
| Admin | ali@example.com | pass123 |
| Customer | sara@example.com | pass123 |

---

## 📸 Screenshots

> Dashboard · Users · Products · Orders · Reports

*(Add screenshots here)*

---

## 📦 Collections Schema

users       → { name, email, password, phone, role, address{} createdAt }
categories  → { name, description }
products    → { name, description, price, stock, categoryId, brand, tags[], specifications{}, createdAt }
carts       → { userId, items[{ productId, name, price, quantity }], totalAmount }
orders      → { userId, products[], shippingAddress{}, status, totalAmount, orderedAt }
reviews     → { userId, productId, rating, comment, createdAt }
payments    → { orderId, amount, paymentMethod, paymentStatus, transactionDate } 

---

## 🔄 Order & Payment Lifecycle

Order:   Pending → Processing → Shipped → Delivered → Cancelled
Payment: Pending → Paid → Refunded
→ Failed
Sync Rules:
Order Cancelled  →  Payment Paid    becomes Refunded
Order Cancelled  →  Payment Pending becomes Failed
Payment Refunded →  Order           becomes Cancelled
Payment Failed   →  Order           becomes Pending

---

## 🏗️ Architecture

UI Layer        →  Swing panels + dialogs
Service Layer   →  Business logic + validation + sync rules
Repository Layer→  MongoDB Java Driver operations
Config Layer    →  Atlas connection singleton

All database credentials are externalized to `config.properties` and excluded from version control.

---

## ⚠️ Notes

- Transactions require MongoDB M10+ or a replica set. On the free M0 tier the checkout flow runs without a session but maintains data consistency through sequential writes.
- Passwords are stored as plaintext for academic demonstration purposes. Production systems must use hashed passwords (e.g. BCrypt).
- The free M0 Atlas cluster has storage and connection limits suitable for development and demonstration only.

---

## 📄 License

This project is for academic purposes. Not intended for production use.

---

*Database Systems Project — BS Computer Science*
