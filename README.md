# Inventorize

Inventorize is built for small to medium businesses that need to manage and monitor product stock in one place. Alongside teams and business accounts, it works with additional microservices for notifications and restocking.

## Tech Stack

- Java 17
- Spring Boot 3.4
- Spring MVC (server-rendered web app)
- Spring Security 6 (form login + role-based access control)
- Spring Data JPA + Hibernate
- MySQL
- Thymeleaf + Thymeleaf Spring Security extras
- Spring Validation (Jakarta Validation)
- Spring Cloud OpenFeign (external notification service integration)
- Lombok
- JUnit 5 + Mockito + Spring Test/MockMvc

## Core Functionalities

### Authentication and Authorization

- Register new users
- Form-based login/logout
- Role-based authorization for `ADMIN`, `MANAGER`, and `EMPLOYEE`
- Method-level security for protected operations (`@PreAuthorize`)
- Custom login success flow

### User Management

- View paginated users
- Edit user profile details
- Create new employees under a business
- View paginated employees for a business
- Remove employees

### Business Management

- Create a business and attach it to the current user
- Edit business contact details
- View paginated businesses
- Toggle business notification setting
- Toggle business restock setting

### Product and Inventory Management

- Create products in a business
- Edit existing products
- Delete products
- View products by business
- Low-stock threshold checks on create/update
- Automatic low-stock notification trigger when stock drops below threshold

### Error Handling and UX

- Centralized exception handling (`ExceptionAdvice`)
- Friendly views for:
  - 404/not found
  - bad request
  - internal server error
- Redirect-safe handling for duplicate key/data-integrity issues (username/email/name conflicts)

### Products and stock

- Product catalog with categories, units, prices, and stock thresholds
- Create, edit, and delete products
- Low-stock detection and alerts
- Restock flow through the dedicated restock service

### Home

- Authenticated home page with current user and business context

## Integrations

Inventorize integrates with two microservices over REST (OpenFeign):

| Service | Role | Default base URL |
|---------|------|------------------|
| **Notification-svc** | Low-stock notifications, preference settings, notification history | `http://localhost:8081` |
| **restock-svc** | Create/process restock orders and list orders by business | `http://localhost:8083` |

Notification service URL is configured via `notification.service.url` in `application.properties`.

## Project Structure

```
src/main/java/bg/softuni/Inventorize/
├── business/     # Business entity, repository, service
├── product/      # Product entity, repository, service + notification client
├── user/         # User entity, repository, service
├── config/       # Security, web config, data initializer
├── security/     # UserData principal, login handler
├── exception/    # Domain exceptions and error handling
├── utils/        # DTO mapper, pagination helpers
└── web/          # MVC controllers and request DTOs
```

## Prerequisites

- JDK 17
- MySQL running locally
- Maven wrapper (`mvnw.cmd` / `mvnw`)
- Optional for full flows: **Notification-svc** and **restock-svc**

## Configuration

Edit `src/main/resources/application.properties` if needed:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/inventorize?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=12345
notification.service.url=http://localhost:8081
```

## Run

Windows:

```bash
mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

App starts on `http://localhost:8080`.

## Tests

```bash
mvnw.cmd test
```
