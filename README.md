# 🚘 AutoCare OS — Enterprise Backend API (`EAP-Server`)

![Java](https://img.shields.io/badge/Java-21-orange.svg?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.1-6DB33F.svg?style=for-the-badge&logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring_Security-6.x-6DB33F.svg?style=for-the-badge&logo=springsecurity)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1.svg?style=for-the-badge&logo=mysql)
![Hibernate](https://img.shields.io/badge/Hibernate-JPA-59666C.svg?style=for-the-badge&logo=hibernate)
![WebSocket](https://img.shields.io/badge/STOMP-WebSockets-2454FF.svg?style=for-the-badge)
![Swagger](https://img.shields.io/badge/OpenAPI-Swagger_3.0-85EA2D.svg?style=for-the-badge&logo=swagger)

---

## 📌 Executive Summary

**AutoCare OS Backend (`EAP-Server`)** is an enterprise-grade, multi-tenant B2B SaaS backend REST API designed for automotive garage and workshop management. Built with **Java 21** and **Spring Boot 3**, the system orchestrates real-time appointment scheduling, technician time tracking, multi-role access control, live support messaging, automated email notifications, and SaaS subscription handling.

> 🔗 **Frontend Web Repository**: [AutoCare OS Frontend (`EAP-Client`)](https://github.com/ChadithDissanayaka/EAP-Client.git)

Designed with clean architecture principles, the backend features a stateless **JWT authentication layer**, asynchronous **STOMP WebSockets** for real-time notifications, **Cloudinary** media integration, and multi-profile environment configurations (Dev, Prod, Test).

---

## 🏗️ System Architecture & Highlights

```mermaid
graph TD
    Client[EAP-Client Angular SPA] -->|HTTPS REST API| Gateway[Spring Security Gateway]
    Client -->|STOMP WebSockets /ws| Broker[Spring STOMP Message Broker]
    
    subgraph Spring Boot 3 Service Layer
        Gateway --> Auth[JWT Auth & Role Guard]
        Auth --> Controllers[REST Controllers]
        Controllers --> Services[Business Logic Services]
        Services --> DB[(MySQL / H2 Database)]
        Services --> Mailer[JavaMailSender SMTP]
        Services --> Cloudinary[Cloudinary CDN]
        Broker --> SupportService[Live Chat & Notifications]
    end
```

### Key Engineering Features

1. **Role-Based Access Control (RBAC)**:
   - `SUPER_ADMIN`: SaaS platform administration, shop approvals, support chat, global platform analytics.
   - `SHOP_OWNER`: Garage configuration, employee management, service catalog, revenue & subscription control.
   - `EMPLOYEE` / `TECHNICIAN`: Work order management, live job logging, time tracking.
   - `CUSTOMER`: Public appointment booking, vehicle registration, service history, quote approvals.

2. **Real-Time STOMP WebSockets**:
   - Bi-directional support chat between workshop owners and SaaS super admins.
   - Live push notifications for appointment assignments, status changes, and work log updates.

3. **Public Lead Generation & Public Endpoints**:
   - Secured `/public/**` endpoints allowing unauthenticated garage owners to request live demos and schedule meetings with automated email notifications sent to SaaS admins.

4. **Multi-Environment & Automated Testing**:
   - Seamless environment switching via Spring Profiles (`dev`, `prod`, `test`).
   - Automated unit & integration testing using **JUnit 5** and **In-Memory H2 Database** (`mvn test`).

---

## 🛠️ Technology Stack

| Component | Technology | Description |
| :--- | :--- | :--- |
| **Language** | **Java 21 LTS** | Modern Java with Virtual Threads & Sealed Classes readiness |
| **Framework** | **Spring Boot 3.4.1** | Core framework for Dependency Injection & REST API |
| **Security** | **Spring Security 6.x** | Stateless JWT authentication & authorization filters |
| **ORM / Data** | **Spring Data JPA & Hibernate** | Object-Relational Mapping & repository abstraction |
| **Relational DB** | **MySQL 8.0** | Main persistent storage for production/dev |
| **In-Memory DB** | **H2 Database** | Super-fast zero-configuration database for `mvn test` |
| **Messaging** | **Spring WebSocket + STOMP** | Sub/Pub real-time event broker |
| **Media Hosting** | **Cloudinary Java SDK** | Cloud storage for shop logos, banners & avatars |
| **Mail Service** | **Spring JavaMailSender** | HTML & Plain Text email notification dispatcher |
| **Documentation** | **SpringDoc OpenAPI 3** | Interactive Swagger UI API playground |

---

## 📂 Project Structure

```text
EAP-Server/src/main/java/com/automobileproject/eap/
├── advisor/            # Global @RestControllerAdvice exception handlers
├── api/                # REST Controllers (Auth, Shop, Vehicle, Appointment, etc.)
├── config/             # Spring Security, CORS, JWT Filter, WebSocket STOMP Config
├── dto/                # Data Transfer Objects (Requests & Responses)
│   ├── request/        # API Request DTOs
│   └── response/       # API Response DTOs
├── entity/             # JPA Entities (User, Shop, Vehicle, Appointment, TimeLog, etc.)
├── exception/          # Custom Domain Exceptions
├── helper/             # Data Seeder & Bootstrapping Utilities
├── mapper/             # Entity-DTO Converter Mappers
├── repository/         # Spring Data JPA Repositories
├── service/            # Service Interfaces
│   └── impl/           # Core Business Logic Implementations
└── util/               # Standard Response Wrappers & Helpers
```

---

## ⚡ Quick Start & Setup

### Prerequisites
- **JDK 21** or later installed.
- **MySQL 8.0+** running locally (or use H2 test profile).
- **Maven 3.8+** (or use included `mvnw.cmd`).

### 1. Environment Configuration
Environment variables can be overridden via `application-dev.properties` or environment settings:

```properties
# Server Port & App URLs
server.port=8080
app.frontend-url=http://localhost:4200

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/eap_dev_multi?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_password

# JWT & Mail Configuration
app.jwt.secret=your_super_secret_jwt_key_minimum_32_characters
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
```

### 2. Build & Run Application
```powershell
# Build application
./mvnw.cmd clean compile

# Run Spring Boot server locally (Dev profile)
./mvnw.cmd spring-boot:run
```

The backend server will start on **`http://localhost:8080`**.

---

## 🧪 Automated Testing

Execute the automated integration test suite using **H2 in-memory database**:

```powershell
# Run all tests using application-test.properties
./mvnw.cmd test
```

---

## 📑 API Documentation (Swagger UI)

Once the application is running, access the interactive OpenAPI documentation:

- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## 👨‍💻 Author & Portfolio

Designed & Developed by **E.J.C. Dissanayaka**  
*Full-Stack Software Engineer | Enterprise Java & Angular Specialist*  
- **GitHub**: [https://github.com/ChadithDissanayaka](https://github.com/ChadithDissanayaka)  
- **LinkedIn**: [www.linkedin.com/in/e-j-chadith-dissanayaka](https://www.linkedin.com/in/e-j-chadith-dissanayaka)  
- **Portfolio**: [https://chadith.vercel.app/](https://chadith.vercel.app/)  
- **Email**: chadithdissanayaka@gmail.com

## 📄 License
This project is licensed under the MIT License — feel free to use it for educational purposes or portfolio showcases!
