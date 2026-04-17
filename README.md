# Automovill — Order Management System

A **RESTful backend API** built with **Spring Boot** for managing users and their orders.
Developed as part of the Automovill backend engineering assignment.

---

##  Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Architecture and Flow](#architecture-and-flow)
- [Database Schema](#database-schema)
- [API Endpoints](#api-endpoints)
- [Sample Requests and Responses](#sample-requests-and-responses)
- [Setup and Running Locally](#setup-and-running-locally)
- [H2 Database Console](#h2-database-console)
- [Running Tests](#running-tests)
- [Configuration](#configuration)

---

## Overview

This project implements a backend order management system with two core modules:

- **User Module** — Create and retrieve users
- **Order Module** — Place orders, retrieve by ID / user / status, and cancel orders

Orders are linked to users via a **many-to-one** relationship. Every order is automatically timestamped on creation and starts with the status `CREATED`. Orders can be cancelled at any time via a dedicated endpoint.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5.13 |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 (In-Memory) |
| Boilerplate | Lombok |
| Build Tool | Maven (with Maven Wrapper) |
| Testing | JUnit 5 + Spring Boot Test |

---

## Project Structure

```
ordermanagement/
├── pom.xml
├── mvnw                                              ← Maven wrapper (Mac/Linux)
├── mvnw.cmd                                          ← Maven wrapper (Windows)
└── src/
    ├── main/
    │   ├── java/com/automovill/ordermanagement/
    │   │   ├── OrdermanagementApplication.java       ← Entry point (@SpringBootApplication)
    │   │   ├── controller/
    │   │   │   ├── UserController.java               ← User REST endpoints (/users)
    │   │   │   ├── OrderController.java              ← Order REST endpoints (/orders)
    │   │   │   └── OrderRequest.java                 ← Request DTO for order creation
    │   │   ├── entity/
    │   │   │   ├── User.java                         ← JPA entity → "users" table
    │   │   │   └── Order.java                        ← JPA entity → "orders" table
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java               ← CRUD for User
    │   │   │   └── OrderRepository.java              ← CRUD + findByUser_Id + findByStatus
    │   │   └── service/
    │   │       ├── UserService.java                  ← User business logic
    │   │       └── OrderService.java                 ← Order business logic
    │   └── resources/
    │       └── application.properties                ← DB, H2 console, JPA config
    └── test/
        └── java/com/automovill/ordermanagement/
            └── OrdermanagementApplicationTests.java  ← Spring context load test
```

---

## Architecture and Flow

This project follows the standard **3-layer Spring Boot architecture**:

```
HTTP Request
      │
      ▼
┌──────────────┐
│  Controller  │  ← Receives HTTP request, calls service, returns response
└──────┬───────┘
       │
       ▼
┌──────────────┐
│   Service    │  ← All business logic: link user, set timestamp, default status
└──────┬───────┘
       │
       ▼
┌──────────────┐
│  Repository  │  ← Spring Data JPA — SQL auto-generated, no raw queries written
└──────┬───────┘
       │
       ▼
┌──────────────┐
│ H2 Database  │  ← In-memory, schema auto-created by Hibernate on startup
└──────────────┘
       │
       ▼
HTTP Response (JSON)
```

**Notable design decisions:**

- `@Table(name = "users")` is set explicitly on `User` to avoid collision with H2's reserved keyword `USER`
- `OrderRepository` uses derived query methods (`findByUser_Id`, `findByStatus`) — Spring Data JPA generates the SQL automatically
- `OrderService.createOrder()` sets `createdAt = LocalDateTime.now()` and `status = "CREATED"` so the caller never has to supply these fields
- Constructor injection is used throughout services for testability and immutability

---

## Database Schema

### `users` table

| Column | Type | Constraints |
|---|---|---|
| `id` | BIGINT | Primary Key, Auto-increment |
| `name` | VARCHAR | NOT NULL |
| `email` | VARCHAR | NOT NULL, UNIQUE |

### `orders` table

| Column | Type | Constraints |
|---|---|---|
| `order_id` | BIGINT | Primary Key, Auto-increment |
| `product_name` | VARCHAR | — |
| `quantity` | INT | — |
| `price` | DOUBLE | — |
| `status` | VARCHAR | Set to `CREATED` automatically |
| `created_at` | TIMESTAMP | Set automatically on creation |
| `user_id` | BIGINT | Foreign Key → `users.id` |

### Entity Relationship

```
users  ──<  orders
(one user can have many orders)
```

### Order Status Values

```
CREATED  ──►  CANCELLED
```

---

## API Endpoints

### User Endpoints (`/users`)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/users` | Create a new user |
| `GET` | `/users/{id}` | Get a user by ID |
| `GET` | `/users` | Get all users |

### Order Endpoints (`/orders`)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/orders/user/{userId}` | Create an order for a specific user |
| `GET` | `/orders/{id}` | Get an order by ID |
| `GET` | `/orders` | Get all orders |
| `PUT` | `/orders/{id}/cancel` | Cancel an order |
| `GET` | `/orders/user/{userId}` | Get all orders belonging to a user |
| `GET` | `/orders/status/{status}` | Get all orders filtered by status |

---

## Sample Requests and Responses

### Create a User

```http
POST /users
Content-Type: application/json

{
  "name": "Alice Johnson",
  "email": "alice@automovill.com"
}
```

```json
{
  "id": 1,
  "name": "Alice Johnson",
  "email": "alice@automovill.com"
}
```

---

### Get a User by ID

```http
GET /users/1
```

```json
{
  "id": 1,
  "name": "Alice Johnson",
  "email": "alice@automovill.com"
}
```

---

### Get All Users

```http
GET /users
```

```json
[
  { "id": 1, "name": "Alice Johnson", "email": "alice@automovill.com" },
  { "id": 2, "name": "Bob Smith",     "email": "bob@automovill.com"   }
]
```

---

### Create an Order

> The `status` and `createdAt` fields are set automatically — you do not need to include them in the request body.

```http
POST /orders/user/1
Content-Type: application/json

{
  "productName": "Brake Pad Set",
  "quantity": 2,
  "price": 1500.00
}
```

```json
{
  "orderId": 1,
  "productName": "Brake Pad Set",
  "quantity": 2,
  "price": 1500.0,
  "status": "CREATED",
  "createdAt": "2024-06-01T10:30:00",
  "user": {
    "id": 1,
    "name": "Alice Johnson",
    "email": "alice@automovill.com"
  }
}
```

---

### Get an Order by ID

```http
GET /orders/1
```

```json
{
  "orderId": 1,
  "productName": "Brake Pad Set",
  "quantity": 2,
  "price": 1500.0,
  "status": "CREATED",
  "createdAt": "2024-06-01T10:30:00",
  "user": { "id": 1, "name": "Alice Johnson", "email": "alice@automovill.com" }
}
```

---

### Get All Orders for a User

```http
GET /orders/user/1
```

```json
[
  {
    "orderId": 1,
    "productName": "Brake Pad Set",
    "quantity": 2,
    "price": 1500.0,
    "status": "CREATED",
    "createdAt": "2024-06-01T10:30:00",
    "user": { "id": 1, "name": "Alice Johnson", "email": "alice@automovill.com" }
  }
]
```

---

### Get Orders by Status

```http
GET /orders/status/CREATED
```

```json
[
  {
    "orderId": 1,
    "productName": "Brake Pad Set",
    "quantity": 2,
    "price": 1500.0,
    "status": "CREATED",
    "createdAt": "2024-06-01T10:30:00",
    "user": { "id": 1, "name": "Alice Johnson", "email": "alice@automovill.com" }
  }
]
```

---

### Cancel an Order

```http
PUT /orders/1/cancel
```

```
Order cancelled successfully
```

---

### Get All Orders

```http
GET /orders
```

Returns a list of all orders across all users.

---

## Setup and Running Locally

### Prerequisites

| Tool | Minimum Version | Download |
|---|---|---|
| Java JDK | 17 | [adoptium.net](https://adoptium.net) |
| Maven | 3.8+ | [maven.apache.org](https://maven.apache.org/download.cgi) |
| IntelliJ IDEA | Any | [jetbrains.com/idea](https://www.jetbrains.com/idea/download) |

Verify your installs:
```bash
java -version    # must show 17.x.x
mvn -version     # must show Apache Maven 3.x.x
```

> **Using the Maven Wrapper?** If you don't want to install Maven globally, this project ships with `mvnw` / `mvnw.cmd` — just use those instead of `mvn` in all commands below.

---

### Step 1 — Clone the Repository

```bash
git clone https://github.com/<your-username>/ordermanagement.git
cd ordermanagement
```

---

### Step 2 — Open in IntelliJ IDEA

1. Launch IntelliJ IDEA
2. Click **File → Open**
3. Navigate to the `ordermanagement` folder (the one containing `pom.xml`)
4. Click **Open**
5. When prompted **"Maven project detected"** → click **Load Maven Project**
6. Wait for IntelliJ to finish indexing (1–2 minutes)

---

### Step 3 — Install Dependencies

Open the IntelliJ terminal (`Alt + F12` on Windows / `Option + F12` on Mac):

```bash
mvn clean install -DskipTests
```

Wait for `BUILD SUCCESS`. This downloads all Spring Boot libraries (~200 MB, first time only).

---

### Step 4 — Run the Application

**Option A — IntelliJ (easiest):**
Open `OrdermanagementApplication.java` → click the green **▶** button next to `main()`.

**Option B — Terminal (Maven):**
```bash
mvn spring-boot:run
```

**Option C — Terminal (Maven Wrapper, no global Maven needed):**
```bash
# Mac / Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

When startup is complete, you will see:
```
Started OrdermanagementApplication in X.XXX seconds (JVM running for X.XXX)
```

The server is now live at **`http://localhost:8080`**

---

### Step 5 — Test the APIs with Postman

1. Download [Postman](https://postman.com) and install it (free, no account required)
2. Open Postman → click **New → HTTP Request**
3. Set the method and paste the URL
4. For `POST` requests → click **Body → raw → JSON** and paste the body
5. Click **Send**

**Recommended testing order:**

```
1. POST  /users                  → Create user (copy the returned "id")
2. GET   /users                  → Confirm user exists
3. POST  /orders/user/1          → Create order for user ID 1
4. GET   /orders                 → See all orders
5. GET   /orders/user/1          → See orders for user 1
6. GET   /orders/status/CREATED  → Filter by CREATED status
7. PUT   /orders/1/cancel        → Cancel order 1
8. GET   /orders/1               → Confirm status changed to CANCELLED
```

---

## H2 Database Console

The H2 in-memory database includes a browser-based SQL console.

With the app running, open your browser and navigate to:

```
http://localhost:8080/h2-console
```

Login credentials:

| Field | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:testdb` |
| User Name | `sa` |
| Password | *(leave blank)* |

Click **Connect**, then inspect your data with SQL:

```sql
SELECT * FROM USERS;
SELECT * FROM ORDERS;
```

> **Note:** H2 is an in-memory database. All data is wiped when the application stops. This is by design for development and testing.

---

## Running Tests

```bash
mvn test
```

The project includes `OrdermanagementApplicationTests` which performs a Spring context load test — it verifies the entire application context boots successfully with all beans wired correctly.

To run tests directly from IntelliJ, right-click `OrdermanagementApplicationTests.java` → **Run**.

---

## Configuration

All settings live in `src/main/resources/application.properties`:

```properties
# H2 In-Memory Database
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA / Hibernate — auto-creates tables from entity classes
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# H2 Web Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

`ddl-auto=update` means Hibernate automatically creates or alters the database tables based on your entity classes on every startup — no SQL scripts or migrations needed.

---

## Author

Built for the **Automovill Backend Engineering Assignment**.
