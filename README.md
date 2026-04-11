# 🍽️ Restaurant Ordering & Menu Management System (ROMS)

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-green?style=for-the-badge&logo=spring)
![Maven](https://img.shields.io/badge/Maven-3.9+-C71A36?style=for-the-badge&logo=apachemaven)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Stripe](https://img.shields.io/badge/Stripe-Payment_Processing-008CDD?style=for-the-badge&logo=stripe)
![Cloudinary](https://img.shields.io/badge/Cloudinary-Image_Hosting-3448C5?style=for-the-badge&logo=cloudinary)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

## 📋 Project Overview

ROMS is a production-ready backend RESTful application that enables restaurants to manage their menus, receive orders, and process secure online payments. Built with modern Java 17 and Spring Boot 3 following industry best practices and clean architecture principles.

✅ Browse Restaurants & Menus  
✅ Image Uploads for Dishes & Restaurants  
✅ Order Placement & Tracking  
✅ Secure Stripe Payment Integration  
✅ Real-time Payment Status Updates  
✅ Robust Exception Handling & Validation

---

## 🛠️ Technology Stack

| Component | Technology |
|-----------|------------|
| Runtime | Java 17 |
| Framework | Spring Boot 3 |
| ORM | Spring Data JPA (Hibernate) |
| Database | MySQL 8 |
| Build Tool | Maven |
| Boilerplate Reduction | Lombok |
| Validation | Jakarta Bean Validation |
| Image Storage | Cloudinary |
| Payment Processing | Stripe API |
| API Documentation | Swagger / OpenAPI 3 |
| Testing | Postman |

---

## ✨ Features

- 🔐 **User Management** with BCrypt password encryption
- 🏪 **Restaurant Management** with Cloudinary image uploads
- 📂 **Category Management** for menu organization
- 🍕 **Dish Management** with pricing and images
- 📦 **Order Processing** with real-time tracking
- 💳 **Stripe Checkout Integration** for secure payments
- 📊 **Payment Status Tracking** (PENDING, PAID, FAILED)
- ❌ **Global Exception Handling** with proper HTTP status codes
- 📝 **DTO Pattern** for request/response handling
- ✅ **Input Validation** using Jakarta annotations
- 🏗️ **Clean Layered Architecture**: Controller → Service → Repository

---

## 🗂️ Database Entities

| Entity | Description |
|--------|-------------|
| `User` | Application users with authentication |
| `Restaurant` | Restaurant profiles with details |
| `Category` | Menu categories (Appetizers, Main Course, etc.) |
| `Dish` | Individual menu items with pricing |
| `Order` | Customer orders with payment tracking |
| `Role` | User roles for access control |

---

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/restaurantordermanagementsystem/roms/
│   │   ├── config/          # Application configurations (Security, Swagger, Stripe, Cloudinary)
│   │   ├── controller/      # REST API controllers
│   │   ├── dto/             # Data Transfer Objects (Request / Response)
│   │   ├── entity/          # JPA Database Entities
│   │   ├── enums/           # Enumeration types (PaymentStatus, etc.)
│   │   ├── exception/       # Custom exceptions & Global Exception Handler
│   │   ├── repository/      # Spring Data JPA repositories
│   │   ├── service/         # Service layer interfaces
│   │   │   └── impl/        # Service implementations
│   │   └── RomsApplication.java
│   └── resources/
│       └── application.properties
└── test/
```

---

## 🚀 Setup Instructions

### 1. Clone Repository
```bash
git clone https://github.com/sk14092001/restaurant_order_management_system.git
cd restaurant_order_management_system
```

### 2. MySQL Setup
```sql
CREATE DATABASE roms_db;
CREATE USER 'roms_user'@'localhost' IDENTIFIED BY 'secure_password';
GRANT ALL PRIVILEGES ON roms_db.* TO 'roms_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Environment Variables
Set these environment variables or update `application.properties`:
```properties
# Database
DB_URL=jdbc:mysql://localhost:3306/roms_db
DB_USERNAME=roms_user
DB_PASSWORD=secure_password

# Cloudinary
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret

# Stripe
STRIPE_PUBLIC_KEY=pk_test_your_public_key
STRIPE_SECRET_KEY=sk_test_your_secret_key
```

### 4. Run Application
```bash
./mvnw spring-boot:run
```

### 5. Access Documentation
Swagger UI: `http://localhost:7000/swagger-ui.html`

---

## ⚙️ Application Configuration

```properties
# Server
server.port=7000

# Database
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# Cloudinary
cloudinary.cloud-name=${CLOUDINARY_CLOUD_NAME}
cloudinary.api-key=${CLOUDINARY_API_KEY}
cloudinary.api-secret=${CLOUDINARY_API_SECRET}

# Stripe
stripe.public-key=${STRIPE_PUBLIC_KEY}
stripe.secret-key=${STRIPE_SECRET_KEY}
stripe.success-url=http://localhost:7000/payment-success
stripe.cancel-url=http://localhost:7000/payment-cancel
```

---

## 📖 API Documentation

### User APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/users` | Create new user |
| GET | `/users` | Get all users |
| GET | `/users/{id}` | Get user by ID |
| PUT | `/users/{id}` | Update user |
| DELETE | `/users/{id}` | Delete user |

### Restaurant & Menu APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/restaurants` | Create restaurant |
| GET | `/restaurants` | List all restaurants |
| POST | `/restaurants/{id}/dishes` | Add dish to restaurant |
| GET | `/restaurants/{id}/dishes` | Get restaurant dishes |
| POST | `/categories` | Create category |
| POST | `/restaurants/{id}/categories/{categoryId}` | Assign category to restaurant |

### Order & Payment APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/orders` | Create new order |
| GET | `/orders/{id}` | Get order details with payment status |
| POST | `/orders/{id}/checkout` | Initiate Stripe checkout |
| GET | `/payment/success` | Payment success callback |
| GET | `/payment/{id}/payment-status` | Check payment status |

---

## 💳 Stripe Test Card Details

Use this card for testing payments in test mode:

| Field | Value |
|-------|-------|
| Card Number | `4242 4242 4242 4242` |
| Expiry Date | Any future date (e.g. `12/30`) |
| CVV | Any 3 digits (e.g. `123`) |
| Name | Any name |

---

## 🧪 Testing

1. Import Postman collection from the repository
2. Create a restaurant and add dishes
3. Place an order using the `/orders` endpoint
4. Initiate checkout with `/orders/{id}/checkout`
5. Complete payment using test card details
6. Verify payment status with `/orders/{id}`

---

## 🔮 Future Enhancements

- 🔑 JWT Authentication & Role-Based Authorization
- 📄 Pagination & Filtering Support
- 🔄 Microservices Architecture Migration
- 🐳 Docker Containerization
- 🔄 CI/CD Pipeline with Jenkins
- ☁️ AWS Deployment
- 📧 Webhook Support for Stripe Payments
- 📱 Mobile Application Integration

---

## 🤝 Contribution Guidelines

1. Fork the repository
2. Create feature branch: `git checkout -b feature/amazing-feature`
3. Commit changes: `git commit -m 'Add amazing feature'`
4. Push to branch: `git push origin feature/amazing-feature`
5. Open Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

```
MIT License

Copyright (c) 2026 Restaurant Ordering & Menu Management System

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

<div align="center">
Made with ❤️ using Spring Boot 3
</div>