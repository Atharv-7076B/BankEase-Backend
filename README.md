# BankEase - Backend (Spring Boot REST API)

BankEase is a secure full-stack banking backend application built using **Spring Boot** and **Java 21**. It delivers a robust RESTful API with role-based access control (RBAC), JWT authentication, transaction processing, and system monitoring.

This repository contains only the backend service application and is fully self-contained.

---

## 🛠️ Technology Stack

* **Language**: Java 21
* **Framework**: Spring Boot 4.0.5
* **Security**: Spring Security 6 (JWT & Refresh Token Flow)
* **Database**: MySQL 8.0+ / H2 (In-memory for testing)
* **Data Access**: Spring Data JPA (Hibernate)
* **API Documentation**: SpringDoc OpenAPI (Swagger UI)
* **Build Tool**: Maven

---

## 🚀 Getting Started

### Prerequisites

Ensure you have the following installed on your machine:
* **Java**: JDK 21
* **Maven**: 3.9.x or higher (or use the included wrapper `./mvnw`)
* **MySQL Server**: 8.0+

### Database Configuration

1. Create a MySQL database named `bankease_db`:
   ```sql
   CREATE DATABASE bankease_db;
   ```

2. Open `src/main/resources/application.properties` (or set the respective environment variables) to configure database credentials:
   ```properties
   SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/bankease_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   SPRING_DATASOURCE_USERNAME=root
   SPRING_DATASOURCE_PASSWORD=your_mysql_password
   ```

### Running Locally

1. Clone or copy this repository:
   ```bash
   git clone <backend-repository-url> BankEase-Backend
   cd BankEase-Backend
   ```

2. Compile and package the application:
   ```bash
   ./mvnw clean package -DskipTests
   ```

3. Run the Spring Boot application:
   ```bash
   ./mvnw spring-boot:run
   ```
   By default, the backend API runs at [http://localhost:8081](http://localhost:8081).

---

## 🔒 JWT Authentication Flow

The application secures endpoints using Spring Security and stateless JSON Web Tokens:
1. **Login**: Client submits credentials to `POST /auth/login`. Returns `accessToken` and `refreshToken` in response.
2. **Accessing API**: Client attaches `accessToken` inside the `Authorization: Bearer <token>` HTTP header.
3. **Session Refresh**: When `accessToken` expires, client requests a new one by sending `refreshToken` to `POST /auth/refresh`.

---

## 📚 API & Swagger Documentation

Once the backend starts up, you can view the interactive API playground via Swagger UI:
* **Swagger Link**: [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)
* **OpenAPI Spec**: [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)

---

## 💻 Available Maven Commands

Use the `./mvnw` (or `mvnw.cmd` on Windows) script in the root directory:
* **Compile and build JAR**: `./mvnw clean package`
* **Run tests**: `./mvnw test`
* **Start local server**: `./mvnw spring-boot:run`
* **Clean target directory**: `./mvnw clean`

---

## 📁 Repository Structure

```text
BankEase-Backend/
├── .mvn/                   # Maven wrapper configuration
├── src/
│   ├── main/
│   │   ├── java/com/bankease/
│   │   │   ├── Config/              # Beans, Seeders, Cors configurations
│   │   │   ├── Controller/          # REST Controllers (Auth, Customer, Employee, Admin)
│   │   │   ├── Domain/              # Enum types (Roles, Account Types)
│   │   │   ├── ExceptionHandler/    # Global Exception Controller Advice
│   │   │   ├── Mapper/              # DTO converters
│   │   │   ├── Model/               # JPA Entity models (User, Transactions, Configs)
│   │   │   ├── Repository/          # Spring Data JPA Repository Interfaces
│   │   │   ├── RequestDTO/          # API Request Payloads
│   │   │   ├── ResponseDTO/         # API Response Payloads
│   │   │   ├── Security/            # JWT Filters and Custom userDetailsService
│   │   │   ├── SecurityConfig/      # Spring Security FilterChain configurations
│   │   │   ├── Service/             # Business Logic interfaces & implementation
│   │   │   └── BankEaseApplication.java # Spring Boot entry point class
│   │   └── resources/
│   │       ├── application.properties # Main application properties
│   │       └── templates/           # E-mail templates (if applicable)
│   └── test/
│       └── java/com/bankease/       # JUnit & MockMvc integration tests
├── pom.xml                 # Maven POM configuration
├── Dockerfile              # Multi-stage Docker file
└── README.md               # Standalone documentation (this file)
```
