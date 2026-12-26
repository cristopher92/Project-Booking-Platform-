# Booking Platform

A full-stack accommodation booking platform designed to support the discovery and reservation of hotels and apartments.

The project is developed collaboratively with a backend-first approach. This repository contains the backend application and the project's analysis and design documentation. The frontend is developed separately by Antonio Manca.

> **Project status:** Work in progress. The backend currently focuses on user management and authentication. The database schema already includes the foundations for the platform's main booking domains; their application-layer implementation is still in progress.

## Table of Contents

- [Project Overview](#project-overview)
- [Development Responsibilities](#development-responsibilities)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Implemented Backend Functionality](#implemented-backend-functionality)
- [Database Design](#database-design)
- [API Documentation](#api-documentation)
- [Getting Started](#getting-started)
- [Running Tests](#running-tests)
- [Project Structure](#project-structure)
- [Roadmap](#roadmap)

## Project Overview

Booking Platform is a web application concept for searching, managing and booking accommodation, including hotels and apartments.

The platform is designed around four main actors:

- **Visitor:** an unauthenticated user who can browse and search for accommodation.
- **Registered User:** an authenticated user who can make and manage bookings.
- **Host:** a user who can register and manage one or more properties, subject to the platform's approval process.
- **Administrator:** a user responsible for managing and supervising users, hosts, properties and bookings.

The planned domain includes property management, bookable units, availability and pricing, bookings, payments, reviews, conversations and notifications.

## Development Responsibilities

The project is developed collaboratively, with a separation of responsibilities between backend and frontend.

### Backend — Cristopher Deidda

Responsible for the backend design and implementation, including:

- Application structure and REST API development with Java and Spring Boot.
- Relational database design and persistence with PostgreSQL and Spring Data JPA.
- Database versioning and schema migrations with Flyway.
- Authentication and security configuration with Spring Security and JWT.
- User management, request validation and backend business logic.

### Frontend — Antonio Manca

Responsible for frontend design and implementation using React. The frontend is maintained separately and communicates with the backend through REST APIs.

### Collaboration

Backend and frontend development are handled separately, with integration between the two components through the backend's REST API. The responsibilities listed above identify each contributor's primary area of work.

## Technology Stack

| Area | Technologies |
|---|---|
| Language | Java 21 |
| Backend framework | Spring Boot 4.2.0 |
| Security | Spring Security, OAuth2 Resource Server, JWT, RSA (RS256), BCrypt |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL 18 |
| Database migrations | Flyway |
| Validation | Jakarta Bean Validation / Spring Validation |
| API documentation | Springdoc OpenAPI 3.2.1 |
| Build tool | Maven |
| Containers | Docker, Docker Compose |
| Frontend | React (developed separately by a teammate) |

## Architecture

The backend follows a layered structure that separates HTTP handling, application logic, persistence and domain representation.

```text
HTTP Client (React frontend / API client)
                  |
                  v
             Controllers
                  |
                  v
               Services
                  |
                  v
             Repositories
                  |
                  v
              PostgreSQL

Cross-cutting components:
- Spring Security and JWT
- DTOs and request validation
- Global exception handling
- Flyway database migrations
```

The codebase separates controllers, services, repositories, entities, DTOs, security configuration and exception handling. DTOs are used for API requests and responses instead of exposing persistence entities directly.

## Implemented Backend Functionality

The following functionality is present in the current backend codebase.

### User Management

- User registration with request validation.
- Password hashing using BCrypt.
- User retrieval by ID, email and phone number.
- Paginated user listing and filtering by role, host status and account status.
- User profile field updates.
- Host upgrade request handling and host status management.
- User role assignment.
- Centralized exception handling for API errors.

### Authentication

- Email and password authentication.
- JWT access-token generation and validation.
- RSA key pair support with RS256 signing.
- Stateless security configuration.
- Current authenticated-user endpoint.
- CORS configuration for the local React development server (`http://localhost:5173`).

The access token is currently configured with a 15-minute lifetime.

> **Security implementation note:** User roles are represented in the domain model and included in JWT authorities. The current HTTP security configuration requires authentication for protected endpoints, but does not yet define fine-grained, role-specific authorization rules for individual user-management operations. This is an area for further implementation.

## Database Design

PostgreSQL is used as the relational database. Flyway manages the schema through versioned SQL migrations, while Hibernate is configured to validate the schema rather than generate or modify it automatically.

The current migrations establish the schema for these areas:

- Users and roles.
- Properties and cancellation policies.
- Property images and amenities.
- Bookable units and their components.
- Unit pricing and availability.
- Bookings and booking items, including nightly booking details.
- Payments.
- Reviews.
- Conversations and messages.
- Notifications.

The database design and project analysis documents are available in the [`docs/`](docs/) directory, including the Entity Relationship Diagram (ERD), functional and non-functional requirements, business rules, use-case specifications and glossary.

**Note:** The presence of database tables and migrations does not imply that the corresponding REST endpoints and business workflows have already been implemented.

## API Documentation

The backend uses Springdoc OpenAPI to generate API documentation.

When the application is running locally, Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

The currently implemented API areas include:

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/login` | Authenticate and obtain an access token |
| `GET` | `/api/auth/me` | Retrieve the currently authenticated user |
| `POST` | `/api/users` | Register a user |
| `GET` | `/api/users` | Retrieve a paginated list of users |
| `GET` | `/api/users/{id}` | Retrieve a user by ID |
| `GET` | `/api/users/by-email` | Retrieve a user by email |
| `GET` | `/api/users/by-phone` | Retrieve a user by phone number |
| `GET` | `/api/users/by-role/{roleName}` | Filter users by role |
| `GET` | `/api/users/by-host-status/{hostStatus}` | Filter users by host status |
| `GET` | `/api/users/by-user-status/{userStatus}` | Filter users by account status |

Additional endpoints support host requests, role assignment, account-status updates, profile updates and user deletion.

## Getting Started

### Prerequisites

Make sure the following tools are installed:

- Java Development Kit (JDK) 21.
- Docker Engine and Docker Compose.
- Git.

Maven is included through the Maven Wrapper, so a separate Maven installation is not required.

### 1. Clone the repository

```bash
git clone https://github.com/cristopher92/Project-Booking-Platform-.git
cd Project-Booking-Platform-
```

### 2. Configure environment variables

Create a local `.env` file from the example:

```bash
cp .env.example .env
```

Edit `.env` and set a local PostgreSQL password. The example file contains the variables used by Docker Compose and the backend:

```dotenv
POSTGRES_DB=booking_platform
POSTGRES_USER=booking_user
POSTGRES_PASSWORD=change_me

JWT_PRIVATE_KEY_PATH=secrets/private.pem
JWT_PUBLIC_KEY_PATH=secrets/public.pem
```

Do not commit `.env` or private keys to version control.

### 3. Generate the RSA key pair

The backend expects an RSA private key in PKCS#8 PEM format and a public key in X.509 PEM format.

From the repository root, create the secrets directory inside `backend`:

```bash
mkdir -p backend/secrets
```

Generate the private and public keys with OpenSSL:

```bash
openssl genpkey -algorithm RSA -out backend/secrets/private.pem -pkeyopt rsa_keygen_bits:2048
openssl pkey -in backend/secrets/private.pem -pubout -out backend/secrets/public.pem
```

The paths in `.env.example` are relative to the backend working directory when the application is started from `backend/`.

### 4. Start PostgreSQL

From the repository root, run:

```bash
docker compose up -d
```

Docker Compose reads the root `.env` file and starts the PostgreSQL 18 container. The backend applies the Flyway migrations at startup.

### 5. Start the backend

Open a terminal and move to the backend directory:

```bash
cd backend
```

Export the variables from the root `.env` file into the current shell, then start the application:

```bash
set -a
source ../.env
set +a
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run` and configure the environment variables in the terminal or IDE run configuration before starting the application. Ensure the JWT key paths resolve from the `backend` working directory.

The backend runs at:

```text
http://localhost:8080
```

## Running Tests

From the `backend/` directory, run:

```bash
./mvnw test
```

On Windows:

```bat
mvnw.cmd test
```

## Project Structure

```text
Project-Booking-Platform-/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/deidda/booking_platform/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── enums/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   ├── security/
│   │   │   │   ├── service/
│   │   │   │   └── validation/
│   │   │   └── resources/db/migration/
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
├── docs/
│   ├── Attori e Azioni.docx
│   ├── Attori e descrizioni.docx
│   ├── Booking_Platform_Business_Rules.docx
│   ├── Booking_Platform_Requisiti.docx
│   ├── Booking_Platform_Use_Case_Specifications.docx
│   ├── Glossario_Booking_Platform.docx
│   └── booking_platform_erd_v4.drawio
├── .env.example
├── docker-compose.yml
└── README.md
```

## Roadmap

The following areas are part of the planned platform scope and are subject to implementation:

- [ ] Complete authentication and authorization, including role-specific access control.
- [ ] Property and bookable-unit management.
- [ ] Property images and amenities management.
- [ ] Availability and pricing management.
- [ ] Accommodation search and availability checks.
- [ ] Booking lifecycle and cancellation management.
- [ ] Payment integration with Stripe Checkout.
- [ ] Reviews and ratings.
- [ ] Conversations and messaging between users and hosts.
- [ ] User notifications.

---

This project is actively under development. Features and documentation will evolve as implementation progresses.
