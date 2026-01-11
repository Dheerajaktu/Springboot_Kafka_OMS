# 🧾 Order Service – Spring Boot Microservices

## 📌 Project Overview

Ye project **Spring Boot based microservices architecture** par bana hai jisme **Order Service** ka main role hai:

* Order create karna
* Order cancel karna
* Product Service se product availability check karna
* Kafka ke through order events publish karna

Architecture ka focus hai **clean code, Java 8 features, REST communication, aur event-driven design**.

---

## 🧠 Tech Stack

* **Java 17 (Java 8+ concepts used)**
* **Spring Boot**
* Spring Web (REST APIs)
* Spring Data JPA
* Hibernate
* REST Template (inter-service communication)
* Kafka (event publishing)
* Lombok
* MySQL / PostgreSQL
* Maven

---

## 🧩 Microservices Involved

### 1️⃣ Order Service (Current App)

* Order create / cancel APIs
* Product availability check
* Kafka events publish

### 2️⃣ Product Service (External)

* Product stock / availability expose karta hai

---

## 📁 Project Structure

```
order-service
 ├── controller
 │   └── OrderController.java
 ├── service
 │   ├── OrderService.java
 │   ├── OrderServiceImpl.java
 │   └── ProductServiceClient.java
 ├── repository
 │   └── OrderRepository.java
 ├── entity
 │   ├── Order.java
 │   └── OrderItem.java
 ├── dto
 │   ├── OrderDto.java
 │   ├── OrderItemDto.java
 │   └── OrderResponse.java
 ├── kafka
 │   └── OrderProducer.java
 └── config
     └── RestTemplateConfig.java
```

---

## 🔄 High-Level Flow (Create Order)

```
Client
  ↓
OrderController
  ↓
ProductServiceClient (availability check)
  ↓
OrderService
  ↓
Database (Order saved)
  ↓
Kafka Event Published
```

---

## 🚀 API Endpoints

### ➕ Create Order

```
POST /api/orders/create
```

**Request Body:**

```json
{
  "orderItems": [
    {
      "skuCode": "IPHONE_15",
      "quantity": 2
    }
  ]
}
```

**Response:**

```json
{
  "orderId": 101,
  "status": "ORDER PLACED"
}
```

---

### ❌ Cancel Order

```
PUT /api/orders/cancel/{orderId}
```

---

## 🔌 Inter-Service Communication

### ProductServiceClient

* `RestTemplate` use karke Product Service ko call karta hai
* Product availability check karta hai
* Fail hone par safe fallback return karta hai

```java
HttpEntity<List<OrderItemDto>> requestEntity = new HttpEntity<>(products, headers);
```

---

## Java 8 Concepts Used

* Streams API (`filter`, `map`, `collect`)
* Lambda Expressions
* Method References (`this::convertToDto`)
* Functional Programming style

Example:

```java
orderItems.stream()
  .filter(item -> isProductAvailable(...))
  .collect(Collectors.toList());
```

---

## 🧵 Transaction Management

```java
@Transactional
public OrderResponse createOrder(...) { }
```

* Database consistency maintain karta hai
* Partial failure se data corrupt nahi hota

---

## 📣 Kafka Event Publishing

Order events Kafka pe publish hote hain:

* `order_placed`
* `order_cancelled`

Use case:

* Inventory update
* Notification service

---

## ⚙️ Configuration

### application.properties

```properties
server.port=8081
product.service.url=http://PRODUCT-SERVICE/api/products
spring.datasource.url=jdbc:mysql://localhost:3306/orderdb
```

---

## 🧪 Error Handling

* Try-catch blocks
* Meaningful logs
* Graceful fallback for external service failure

---

## 🎯 Best Practices I Followed
* Constructor Injection (no field `@Autowired`)
* DTO pattern
* Service layer business logic
* Controller thin rakha gaya hai
* External service calls isolated

---

## ▶️ How to Run

```bash
mvn clean install
mvn spring-boot:run
```

---


