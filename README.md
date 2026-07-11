# Inventorize

Inventorize is a Spring Boot inventory management application for businesses that need to manage teams, products, and stock alerts from a web UI.

## Tech Stack

- Java 17
- Spring Boot 3.4
- Spring MVC (server-rendered web app)
- Spring Security 6 (form login + role-based access control)
- Spring Data JPA + Hibernate
- MySQL (runtime database)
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

## Supported Features (At a Glance)

- Multi-role user model (admin/manager/employee)
- Business-scoped inventory data
- Pagination for lists
- Form validation for all major create/edit flows
- Secure password storage (BCrypt)
- Startup data initialization (default admin + business)
- API endpoint for notification forwarding

## Integrations with Other Systems

### External Notification Service

Inventorize integrates with an external notification system via OpenFeign:

- Feign client: `NotificationServiceClient`
- Base URL: `http://localhost:8081/api/v1/notification-svc`
- Outbound calls:
  - `POST /notifications/low-stock`
  - `GET /notifications/business/{businessId}`

### Internal API Endpoint

The app also exposes an internal API endpoint used for low-stock notification forwarding:

- `POST /api/v1/notifications/low-stock`

## Project Structure

- `src/main/java/bg/softuni/Inventorize/web` - MVC controllers and global exception advice
- `src/main/java/bg/softuni/Inventorize/*/service` - business logic
- `src/main/java/bg/softuni/Inventorize/*/repository` - JPA repositories
- `src/main/java/bg/softuni/Inventorize/*/model` - domain entities
- `src/main/java/bg/softuni/Inventorize/web/dto` - request/response DTOs
- `src/main/resources/templates` - Thymeleaf templates
- `src/main/resources/application.properties` - runtime configuration
- `src/test/java` - unit and API tests (including MockMvc-based API tests)

## Local Setup

## Prerequisites

- JDK 17
- Maven wrapper (`mvnw`/`mvnw.cmd`) is already included
- MySQL running locally

## Configuration

Default config is in `src/main/resources/application.properties`:

- DB URL: `jdbc:mysql://localhost:3306/inventorize?createDatabaseIfNotExist=true`
- DB user/password: currently set in properties
- Notification service URL: `http://localhost:8081`

Adjust these values for your local environment before running in shared/production-like setups.

## Run

On Windows:

`mvnw.cmd spring-boot:run`

On macOS/Linux:

`./mvnw spring-boot:run`

## Run Tests

All tests:

`mvnw.cmd test`

Only API tests:

`mvnw.cmd -Dtest=*ApiTest test`

## Notes

- The project currently uses server-side rendering with Thymeleaf (not a separate SPA frontend).
- Database schema is managed via `spring.jpa.hibernate.ddl-auto=update`.
- Default bootstrap admin/business data is initialized on startup when missing.
