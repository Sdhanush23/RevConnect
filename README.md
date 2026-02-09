# 🚀 RevConnect – Role-Based Professional Networking Platform (Console Application)

RevConnect is a fully-featured, role-based professional networking platform built using **Core Java, JDBC, and Oracle Database**.  
It simulates real-world networking systems like LinkedIn, supporting advanced features such as posts, feeds, analytics, connections, privacy control, business product showcase, promotional posts, and notifications.

This project demonstrates strong understanding of:
- Layered Architecture
- DAO Design Pattern
- JDBC Database Integration
- Role-Based Access Control
- Real-World System Modeling
- Clean Separation of Concerns

---

# 📌 Project Overview

RevConnect allows users to:

- Register and login
- Create posts (with scheduling support)
- Like and comment on posts
- Follow users
- Send and accept connection requests
- Toggle account privacy
- Search users and hashtags
- View trending hashtags
- Pin and unpin posts
- Receive notifications
- View analytics (Creator & Business accounts)
- Create promotional posts (Business accounts)
- Manage products and business links (Business accounts)

---

# 🏗 System Architecture

RevConnect follows a **Layered Architecture**:

```
UI Layer (Dashboard / CLI)
        ↓
Service Layer (Business Logic)
        ↓
DAO Layer (Database Access via JDBC)
        ↓
Oracle Database
```

### Architecture Diagram

![Architecture Diagram](database/RevConnectArchitechture.png)

```mermaid
flowchart TB
    UI[UI Layer - Dashboards]
    Service[Service Layer - Business Logic]
    DAO[DAO Layer - JDBC Operations]
    DB[(Oracle Database)]

    UI --> Service
    Service --> DAO
    DAO --> DB
```

---

# 🧠 Design Patterns Used

- DAO Pattern
- Layered Architecture
- Separation of Concerns
- Role-Based Polymorphism (PersonalDashboard → CreatorDashboard → BusinessDashboard)

---

# 👤 User Roles

## 1️⃣ Personal Account
- Create, edit, delete posts
- Like and comment
- Follow users
- Send/accept connection requests
- Toggle account privacy (Public / Private)
- View notifications

## 2️⃣ Creator Account
Includes all Personal features PLUS:
- Schedule posts
- View analytics dashboard
- Engagement statistics

## 3️⃣ Business Account
Includes all Creator features PLUS:
- Create promotional posts 🚀
- Tag products in posts
- Create/Edit/Delete products
- Add/Delete business links
- View business analytics
- Product showcase system

---

# 🗄 Database Design

RevConnect uses a normalized relational schema with foreign key constraints.

## ER Diagram
![ER Diagram](database/RevERD.jpg)
```mermaid
erDiagram

    USERS ||--o{ POSTS : creates
    USERS ||--o{ COMMENTS : writes
    USERS ||--o{ LIKES : likes
    USERS ||--o{ FOLLOWERS : follows
    USERS ||--o{ CONNECTIONS : connects
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--|| PROFILES : has
    USERS ||--o{ PRODUCTS : owns
    USERS ||--o{ BUSINESS_LINKS : adds

    POSTS ||--o{ COMMENTS : has
    POSTS ||--o{ LIKES : receives
    POSTS ||--o{ HASHTAGS : contains

    USERS {
        int user_id PK
        string username
        string email
        string password
        string user_type
        boolean is_private
    }

    POSTS {
        int post_id PK
        int user_id FK
        string content
        boolean is_promotional
        boolean is_scheduled
        timestamp created_at
    }

    COMMENTS {
        int comment_id PK
        int post_id FK
        int user_id FK
        string comment_text
    }

    LIKES {
        int like_id PK
        int post_id FK
        int user_id FK
    }

    PRODUCTS {
        int product_id PK
        int business_id FK
        string product_name
        double price
        int stock
    }

    BUSINESS_LINKS {
        int link_id PK
        int business_id FK
        string link_title
        string link_url
    }
```

---

# 🔁 Application Flow

```mermaid
flowchart TD
    Start[Start Application]
    Login[Login / Register]
    Dashboard[Role-Based Dashboard]
    Action[User Action]
    Service[Service Layer Validation]
    DAO[Database Operation]
    Result[Display Result]

    Start --> Login
    Login --> Dashboard
    Dashboard --> Action
    Action --> Service
    Service --> DAO
    DAO --> Result
    Result --> Dashboard
```

---

# 🔔 Notification System

Notifications are generated when:
- A user likes your post
- A user comments on your post
- Someone follows you
- A connection request is sent
- A connection request is accepted

Supports:
- Mark single notification as read
- Mark all notifications as read

---

# 📊 Analytics System

Available for Creator & Business accounts:

- Total impressions
- Unique reach
- Like count
- Comment count
- Engagement insights

---

# 🔐 Privacy System

Personal accounts can toggle:
- 🌍 Public
- 🔒 Private

Private accounts:
- Only connected users can view profile

---

# 🔍 Feed Features

- View all posts
- Filter by user type
- Search by hashtag
- View trending hashtags
- Re-post functionality
- Pin / Unpin posts
- Promotional post highlighting

---

# 🛠 Technology Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Database | Oracle |
| Database Connectivity | JDBC |
| Logging | Log4j2 |
| Build Tool | Maven |
| Architecture | Layered Architecture |
| Pattern | DAO Pattern |
| Testing | JUnit |
---

# 📂 Project Structure

```
com.revconnect
│
├── controller
│   └── Main.java
│
├── ui
│   ├── PersonalDashboard.java
│   ├── CreatorDashboard.java
│   └── BusinessDashboard.java
│
├── service
│   ├── UserService.java
│   ├── PostService.java
│   ├── AnalyticsService.java
│   └── ...
│
├── dao
│   ├── UserDAO.java
│   ├── PostDAO.java
│   └── ...
│
├── model
│   ├── User.java
│   ├── Post.java
│   ├── Product.java
│   └── ...
│
└── util
    └── DBConnection.java
```

---

# 🧪 Testing

- Unit tested DAO and Service layers
- Validation tested with invalid inputs
- Exception handling verified
- Logging tested via Log4j2

---

# ▶️ How To Run

1. Clone repository
2. Configure Oracle database
3. Update DB credentials in `DBConnection.java`
4. Run `Main.java`

---

# 🏆 Key Highlights

✔ Role-Based Architecture  
✔ Clean Layer Separation  
✔ DAO Pattern Implementation  
✔ Complex Relationship Modeling  
✔ Real-World Business Simulation  
✔ Analytics Module  
✔ Notification Engine  
✔ Privacy Control  
✔ Scheduled Post System  
✔ Product Showcase System  
✔ Promotional Marketing Module  

---

# 🚀 Future Enhancements

- Spring Boot REST API version
- React frontend
- JWT Authentication
- Image uploads
- Pagination support
- Microservices architecture

---

# 👨‍💻 Developed By
Dhanush  Shetty
---

⭐ If you found this project interesting, feel free to star the repository.
