# Configuration Workflow Automation Tool

A Java 17 + Spring Boot backend service that automates manual configuration updates for different environments (**DEV**, **QA**, **PROD**) using REST APIs.

Instead of manually editing configuration values in databases or files, users can create, view, update, delete, and audit configuration changes through APIs.

## Why this project
Manual config changes are error-prone and hard to track. This tool provides:
- Centralized config management APIs
- Validation and consistent error responses
- Audit history for every change (old value, new value, who changed it, when)
- Soft delete to preserve traceability

## Tech Stack
- Java 17
- Spring Boot 3 (Web, Data JPA, Validation)
- MySQL
- Maven
- Lombok
- SLF4J / Logback
- JUnit 5 + Mockito

## Project Structure
```text
src/main/java/com/pranay/configtool
├── controller
├── service
│   └── impl
├── repository
├── entity
├── dto
└── exception
```

## Setup and Run Locally

### Prerequisites
- Java 17+
- Maven
- MySQL

### 1. Create database
```sql
CREATE DATABASE config_db;
```

### 2. Configure database credentials
Update `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

### 3. Run the app
```bash
mvn spring-boot:run
```

App URL: `http://localhost:8080`

### 4. Run tests
```bash
mvn test
```

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/configs` | Create a configuration |
| GET | `/api/configs` | Get all configs (optional `?environment=DEV`) |
| GET | `/api/configs/{key}?environment=PROD` | Get config by key + environment |
| PUT | `/api/configs/{key}` | Update a config value |
| DELETE | `/api/configs/{key}?environment=PROD&updatedBy=pranay` | Soft delete a config |
| GET | `/api/configs/{key}/audit?environment=PROD` | Get audit history |

## Sample Request (Create)
```json
{
  "configKey": "payment.timeout",
  "configValue": "30",
  "environment": "PROD",
  "description": "Payment timeout in seconds",
  "updatedBy": "pranay"
}
```

## Sample Request (Update)
```json
{
  "environment": "PROD",
  "configValue": "60",
  "description": "Payment timeout in seconds (updated)",
  "updatedBy": "pranay"
}
```

## Business Rules
- `config_key + environment` must be unique
- `configValue` cannot be empty
- `environment` must be one of `DEV`, `QA`, `PROD`
- Every create/update/delete action is recorded in `config_audit_log`
- Soft delete is used (`is_active=false`) to keep audit history

## Error Handling
The API returns meaningful error responses with status codes:
- `200 OK`
- `201 Created`
- `204 No Content`
- `400 Bad Request` (validation/input errors)
- `404 Not Found`
- `409 Conflict` (duplicate config)
- `500 Internal Server Error`

## Run with Docker (optional)
```bash
docker compose up --build
```
This starts MySQL and the app together. The API will be available at `http://localhost:8080`.

## Swagger / OpenAPI
After starting the app, open:
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Postman
Import `postman_collection.json` into Postman to test all endpoints quickly.

## CI/CD
GitHub Actions workflow (`.github/workflows/deploy.yml`) runs tests on pushes/PRs and deploys to EC2 on pushes to `main` (requires GitHub repo secrets).

## Future Improvements
- Add authentication/role-based access (admin vs viewer)
- Add pagination/filtering for configs and audit logs
- Deploy on AWS (EC2 + RDS) for cloud deployment experience
- Add integration tests with Testcontainers (MySQL)
