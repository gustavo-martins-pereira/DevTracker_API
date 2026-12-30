# DevTracker API

**Manage clients, development projects, and project finances through a Java REST API.**

[![Ler este README em Português (Brasil)](https://img.shields.io/badge/README-Ler_em_Portugu%C3%AAs_(Brasil)-009739?style=for-the-badge)](README.md)

![Java 25](https://img.shields.io/badge/Java-25-ED8B00?style=flat-square)
![Spring Boot 4.2.0](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=flat-square)
![Database H2](https://img.shields.io/badge/Database-H2-09476B?style=flat-square)
![Docker Compose](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square)
![License Unlicense](https://img.shields.io/badge/License-Unlicense-blue?style=flat-square)

DevTracker API connects clients to development projects and records their income and expenses. Projects support fixed-price and hourly-rate pricing, while financial transactions can be retrieved in BRL or converted to USD using an external exchange-rate provider.

Built as a backend learning project, it brings together REST endpoints, business rules, persistence, automated tests, and containerized execution.

## Contents

- [Features](#features)
- [Technology stack](#technology-stack)
- [Authentication and security](#authentication-and-security)
- [Architecture](#architecture)
- [Getting started](#getting-started)
- [Running with Docker](#running-with-docker)
- [API endpoints](#api-endpoints)
- [Swagger documentation](#swagger-documentation)
- [Postman collection](#postman-collection)
- [Request examples](#request-examples)
- [Validation and errors](#validation-and-errors)
- [Testing](#testing)
- [Configuration and data](#configuration-and-data)
- [License](#license)
- [Author](#author)

## Features

- Register users and sign in to receive a JWT.
- Protect operations with stateless authentication and BCrypt password hashing.
- Create, find, update, and deactivate clients.
- Create fixed-price projects with a budget or hourly-rate projects with an hourly rate.
- Track worked hours, project dates, and status.
- Filter projects by status: `IN_PROGRESS`, `COMPLETED`, or `CANCELLED`.
- Record project income and expenses.
- Retrieve financial transactions by ID or project.
- Return transaction amounts in BRL or convert them to USD.
- Validate request fields and return structured error responses.
- Explore and try the endpoints through interactive Swagger UI documentation.
- Run the API with Docker Compose and persistent H2 storage.

> [!NOTE]
> Client deletion is a soft delete: the client is marked inactive rather than removed from the database.

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 25 | Application language and runtime |
| Spring Boot 4.2.0 / Spring MVC | REST API and application configuration |
| Spring Security / BCrypt | Authentication, access control, and password hashing |
| Auth0 Java JWT 4.6.2 | JWT issuance and verification |
| Spring Data JPA / Hibernate | Persistence and entity mapping |
| H2 | Embedded database |
| Jakarta Bean Validation | Request validation |
| MapStruct | Mapping between entities and DTOs |
| Lombok | Generated constructors and accessors |
| springdoc-openapi 3.2.1 / Swagger UI | OpenAPI specification and interactive documentation |
| JUnit Jupiter, Mockito, MockMvc | Automated service and controller tests |
| Maven Wrapper | Build and dependency management |
| Docker / Docker Compose | Image creation, configuration, and persistent storage |

## Authentication and security

Register a user with `POST /auth/register`, then send the same credentials to `POST /auth/login`. Both accept required `username` and `password` fields. Registration returns `204 No Content`, rejects duplicate usernames with `409`, and stores a BCrypt password hash.

Login returns `200 OK` with a JSON body shaped as `{"token":"<jwt>"}`. The JWT uses HS256, sets the issuer to `DevTracker API`, includes the username in `sub`, and expires after two hours. Sign in again to obtain a new token after expiration.

The configuration permits `POST /auth/**`, the Swagger documentation (`/swagger-ui.html`, `/swagger-ui/**`, and `/v3/api-docs/**`), and the H2 console (`/h2-console/**`). All other routes require authentication, including clients, projects, transactions, and exchange rates. Send the token in the `Authorization` header for protected requests.

```http
Authorization: Bearer <jwt>
```

`SecurityFilter` verifies the JWT, loads the user, and places their authorities in the Spring Security context before authorization. All users receive `ROLE_USER`. Current queries share clients, projects, and transactions among authenticated users without filtering by owner.

### Signing key

For local execution, set `JWT_SECRET` in the environment before starting the API, including when running the JAR.

```powershell
$env:JWT_SECRET = "replace-with-a-strong-random-key"
.\mvnw.cmd spring-boot:run
```

`application.properties` uses `api.security.jwt.secret=${JWT_SECRET:12345}`. The value `12345` is the development fallback. The variable must be available to the Java process. A `.env` file alone is not loaded by the Maven command or the JAR.

## Architecture

The application separates HTTP handling, business operations, persistence, and DTO mapping.

```text
HTTP request
    |
    v
SecurityFilter (JWT) -> Spring Security -> Controller -> Service -> Repository -> H2
                 |
                 +-> Mapper -> Response DTO
                 |
                 +-> Currency integration, when USD conversion is requested
```

```text
src/
├── main/
│   ├── java/com/gustavomp/devtrackerapi/
│   │   ├── annotations/    # Custom validation annotations
│   │   ├── configs/       # Security, OpenAPI, and integration configuration
│   │   ├── filters/       # JWT authentication filter
│   │   ├── controllers/   # HTTP endpoints
│   │   ├── dtos/          # Request and response records
│   │   ├── exceptions/    # Exceptions and HTTP error handling
│   │   ├── integrations/  # External API client
│   │   ├── mappers/       # MapStruct mappings
│   │   ├── models/        # Entities and enums
│   │   ├── repositories/  # Spring Data repositories
│   │   ├── services/      # Business operations
│   │   └── validators/    # Custom validation rules
│   └── resources/
│       └── application.properties
└── test/java/com/gustavomp/devtrackerapi/
    ├── controllers/
    ├── services/
    └── suites/
```

## Getting started

### Requirements

- JDK 25.
- Git.
- Docker Desktop with Linux containers and Docker Compose, if using containers.

Maven is supplied through the repository's wrapper.

### Clone and build

The commands below use Windows PowerShell.

```powershell
git clone https://github.com/gustavo-martins-pereira/DevTracker_API.git
cd DevTracker_API
.\mvnw.cmd clean verify
```

On Linux or macOS, use `./mvnw` instead of `.\mvnw.cmd`. If necessary, first run `chmod +x mvnw`.

### Run locally

```powershell
.\mvnw.cmd spring-boot:run
```

The local API is available at [http://localhost:8080](http://localhost:8080).

Alternatively, run the packaged application:

```powershell
java -jar target/devtrackerapi-1.1.0.jar
```

> [!NOTE]
> Local execution uses an in-memory H2 database and `create-drop`. Data is temporary and does not survive application shutdown.

## Running with Docker

### 1. Configure the database password

```powershell
Copy-Item .env.example .env
```

Edit `.env` and set a local development password:

```dotenv
DB_PASSWORD=replace-with-your-local-password
JWT_SECRET=replace-with-a-strong-random-key
```

`.env.example` also contains `JWT_SECRET`, but the current `compose.yaml` only forwards variables declared in `environment`. To supply your key to the container, add the following line to that block before starting Compose and set `JWT_SECRET` in `.env`.

```yaml
JWT_SECRET: "${JWT_SECRET:?Set JWT_SECRET in .env}"
```

Without this forwarding, the container uses the `12345` fallback from `application.properties`.

The real `.env` file is excluded from Git. Keep credentials out of commits.

### 2. Package and start

```powershell
.\mvnw.cmd clean verify
docker compose up -d --build
```

The Dockerfile copies the JAR from `target/`; it does not compile Java source. Rebuild the JAR before rebuilding the image after code changes.

The container API is available at [http://localhost:8081](http://localhost:8081). Compose maps host port `8081` to container port `8080` and binds it to localhost.

### 3. Check status and logs

```powershell
docker compose ps
docker compose logs -f api
```

### 4. Stop or restart

```powershell
docker compose down
docker compose up -d
```

The named volume preserves the file-based H2 database across container replacement.

> [!WARNING]
> `docker compose down -v` also deletes the database volume. Use it only when you intend to discard the stored data.

## API endpoints

Use `http://localhost:8080` for local execution or `http://localhost:8081` for Docker Compose.

### Authentication

| Method | Endpoint | Access | Successful response |
| --- | --- | --- | --- |
| POST | `/auth/register` | Public | `204`, empty body |
| POST | `/auth/login` | Public | `200`, with `token` |

All business endpoints below require the Bearer header.

### Clients

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/clients` | Create a client |
| GET | `/clients` | List active clients |
| GET | `/clients?name=Ana` | Find an active client by name |
| PUT | `/clients?id=1` | Update a client |
| DELETE | `/clients?id=1` | Deactivate a client |

### Projects

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/projects` | Create a project |
| GET | `/projects` | List projects |
| GET | `/projects?projectStatus=COMPLETED` | Filter projects by status |
| GET | `/projects/1` | Find a project by ID |
| PUT | `/projects?id=1` | Update project details |
| PATCH | `/projects?id=1` | Update project status |

### Financial transactions

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/financial-transactions` | Create a transaction |
| GET | `/financial-transactions?projectId=1` | List transactions for a project |
| GET | `/financial-transactions?projectId=1&currency=USD` | List transactions with USD amounts |
| GET | `/financial-transactions/1` | Find a transaction by ID |
| GET | `/financial-transactions/1?currency=USD` | Find a transaction with its USD amount |
| DELETE | `/financial-transactions/1` | Delete a transaction |

BRL is the default response currency. USD conversion changes the returned amount without modifying the stored transaction amount.

### Exchange rate

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/awesomeapi/currency/usd-brl` | Retrieve the USD/BRL exchange rate |

>Currency conversion and the exchange-rate endpoint require access to the external provider.

## Swagger documentation

The API publishes an OpenAPI specification generated by springdoc-openapi and an interactive Swagger UI for browsing and trying the endpoints in a browser.

| Resource | Local execution | Docker Compose |
| --- | --- | --- |
| Swagger UI | `http://localhost:8080/swagger-ui.html` | `http://localhost:8081/swagger-ui.html` |
| OpenAPI specification (JSON) | `http://localhost:8080/v3/api-docs` | `http://localhost:8081/v3/api-docs` |

The documentation pages are public and do not require a token. To run protected requests from Swagger UI:

1. Register a user with `POST /auth/register` and sign in with `POST /auth/login` from the UI itself, using **Try it out**.
2. Copy the `token` value from the login response.
3. Select **Authorize**, paste the token into the `bearer-key` field (without the `Bearer` prefix), and confirm.
4. Run the client, project, transaction, and exchange-rate requests. Swagger UI sends the `Authorization: Bearer <jwt>` header automatically.

`SpringDocConfig` defines the `bearer-key` security scheme (HTTP Bearer, JWT format), and the protected controllers apply it with `@SecurityRequirement`. Reusable error responses are also defined in `SpringDocConfig`, and endpoints reference them with `@ApiResponse`. The `/v3/api-docs` JSON can also be imported into OpenAPI-compatible tools such as Postman.

## Postman collection

Import the [DevTracker Postman collection](postman/DevTracker.postman_collection.json) to explore the API without writing HTTP requests manually.

The collection contains 21 saved requests organized into five folders:

| Folder | Requests |
| --- | --- |
| User | Register a user and sign in |
| Client | Create, list, find by name, update, and deactivate |
| Project | Create, list, filter by status, find by ID, update details, and update status |
| Financial Transaction | Create, list by project, retrieve by ID, request USD amounts, and delete |
| Awesome API | Retrieve the exchange rate; includes a conversion request not yet implemented |

In the **User** folder, run **Register** (`POST /auth/register`) first, then **Login** (`POST /auth/login`). Both include a JSON body with `username` and `password`. The `dev` values are sample input. Copy the returned `token` value and configure **Authorization → Bearer Token** on protected requests. The collection requires manual Bearer configuration because it includes neither inherited authentication nor a script that stores the token automatically.

### Import and configure

1. Open Postman, choose **Import**, and select `postman/DevTracker.postman_collection.json`.
2. Open the imported collection and its **Variables** tab.
3. Set `CARREIRA_BACKEND_JAVA_CHECKPOINT_1_DEVTRACKER` to the appropriate base URL:

   | Execution mode | Variable value |
   | --- | --- |
   | Local Spring Boot application | `http://localhost:8080` |
   | Docker Compose | `http://localhost:8081` |

4. Save the collection settings and open a request.
5. Review its JSON body, query parameters, and IDs before choosing **Send**.

The exported variable is intentionally blank. Requests use it as follows:

```text
{{CARREIRA_BACKEND_JAVA_CHECKPOINT_1_DEVTRACKER}}/clients
```

After registering, signing in, and configuring the Bearer token, create a client, then a project linked to that client, then financial transactions linked to the project. Replace example IDs with the IDs returned by your API. For the find-by-name request, replace the placeholder `name` query value with an existing client's name.

> [!NOTE]
> The collection includes `GET /awesomeapi/currency/convert?amount=100`, which is not implemented in the current local controller. Use the transaction endpoints with `currency=USD` for the implemented conversion functionality.

## Request examples

Create a client first, then use its returned ID to create a project. Use the returned project ID when creating transactions. The IDs below are examples.

### Register and sign in

Both endpoints accept the same input shape. Call `POST /auth/register` first, then `POST /auth/login`.

```json
{
  "username": "dev",
  "password": "example-password"
}
```

Login returns:

```json
{
  "token": "<jwt>"
}
```

PowerShell flow using the Docker URL:

```powershell
$baseUrl = "http://localhost:8081"
$credentials = @{ username = "dev"; password = "example-password" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "$baseUrl/auth/register" -ContentType "application/json" -Body $credentials
$login = Invoke-RestMethod -Method Post -Uri "$baseUrl/auth/login" -ContentType "application/json" -Body $credentials
$headers = @{ Authorization = "Bearer $($login.token)" }
Invoke-RestMethod -Method Get -Uri "$baseUrl/clients" -Headers $headers
```

### Create a client

`POST /clients`

```json
{
  "name": "Ana",
  "email": "ana@example.com",
  "phone": "12345678",
  "active": true
}
```

Example using PowerShell with the Docker URL:

```powershell
$body = @{
    name = "Ana"
    email = "ana@example.com"
    phone = "12345678"
    active = $true
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "http://localhost:8081/clients" -ContentType "application/json" -Headers $headers -Body $body
```

### Create a fixed-price project

`POST /projects`

```json
{
  "name": "Portfolio Website",
  "description": "Design and development of a portfolio website",
  "workedHours": 0,
  "startDate": "2026-01-01",
  "dueDate": "2026-01-30",
  "projectStatus": "IN_PROGRESS",
  "clientId": 1,
  "projectType": "FIXED_PRICE",
  "budget": 2500
}
```

For an hourly-rate project, use `"projectType": "HOURLY_RATE"` and replace `budget` with a positive `hourlyRate`.

### Record project income

`POST /financial-transactions`

```json
{
  "description": "Initial project payment",
  "amount": 500,
  "date": "2026-01-01",
  "transactionType": "INCOME",
  "projectId": 1
}
```

Use `EXPENSE` to record an expense. The amount must remain positive; the transaction type identifies its direction.

### Update project status

`PATCH /projects?id=1`

```json
{
  "projectStatus": "COMPLETED"
}
```

## Validation and errors

Requests are validated before service execution. Examples include required fields, email format, an eight-digit client phone number, positive monetary amounts, and valid enum values.

Project creation also validates the pricing type: fixed-price projects require a positive budget, and hourly-rate projects require a positive hourly rate.

| Status | Meaning |
| --- | --- |
| 200 | Successful read or update |
| 201 | Resource created |
| 204 | Successful user registration, deletion, or deactivation, with no response body |
| 400 | Invalid request, conversion failure, or invalid argument |
| 401 | Invalid login credentials or missing authentication on protected routes |
| 404 | Requested resource not found |
| 409 | Conflicting resource |
| 502 | External currency provider failure |
| 500 | Unexpected server error |

Errors handled by `GlobalExceptionHandler` contain `timestamp`, `status`, and `error`. The error value may be a message or a map of field errors.

Illustrative validation response:

```json
{
  "timestamp": "2026-01-01T12:00:00",
  "status": 400,
  "error": {
    "email": "Invalid email format"
  }
}
```

Failures raised in the JWT filter follow Servlet-chain error handling. The controller exception handler does not guarantee the same JSON shape or status for invalid or expired tokens.

## Testing

The project uses JUnit Jupiter and Mockito for service tests, plus MockMvc for controller request and response tests.

Run the standard Maven verification lifecycle:

```powershell
.\mvnw.cmd clean verify
```

Run the grouped controller and service suites explicitly:

```powershell
.\mvnw.cmd "-Dtest=AllTestsSuite" test
```

In IntelliJ, run `AllTestsSuite` to browse tests by controller and service entity:

```text
All Tests
├── Controllers
│   ├── Client Controller
│   ├── Project Controller
│   ├── Financial Transaction Controller
│   └── Authentication Controller
└── Services
    ├── Client
    ├── Financial Transaction
    ├── Project
    └── User
```

Authentication tests cover registration, login, DTO validation, user lookup, and username conflicts. Controller tests use MockMvc with `standaloneSetup`, which does not exercise the full security filter chain. Also check requests without a token and with a valid token against the running application.

Suites organize existing tests. Choose either the aggregate suite or ordinary test discovery for a run to avoid executing the same cases twice.

## Configuration and data

| Setting | Local defaults | Docker Compose |
| --- | --- | --- |
| Host port | 8080 | 8081 |
| Container port | Not applicable | 8080 |
| H2 storage | In memory | File at `/data/devtracker` |
| Hibernate schema handling | `create-drop` | `update` |
| Database password | Empty | Supplied through `DB_PASSWORD` |
| JWT key | `JWT_SECRET`, falling back to `12345` | Falls back to `12345` until the variable is forwarded |
| H2 browser console | Enabled and public at `/h2-console` | Disabled |
| Swagger UI | Public at `/swagger-ui.html` | Public at `/swagger-ui.html` |

Compose mounts the `devtracker-data` named volume at `/data`. Its actual Docker name normally includes the Compose project prefix.

This is a learning setup. Before exposing the API publicly, review access control, dependency advisories, database migrations, and deployment configuration.

## License

This project is free and unencumbered software released into the public domain under [The Unlicense](LICENSE).

## Author

Developed by [Gustavo Martins Pereira](https://github.com/gustavo-martins-pereira).
