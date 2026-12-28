# Frontend Routes and API Integration

## Table of contents

- [Overview](#overview)
- [Technical stack](#technical-stack)
- [Local development environment](#local-development-environment)
- [Frontend architecture](#frontend-architecture)
- [Frontend routes](#frontend-routes)
- [Shared UI components](#shared-ui-components)
- [API configuration](#api-configuration)
- [API endpoints](#api-endpoints)
  - [User registration](#user-registration)
  - [User login](#user-login)
  - [Get registered users](#get-registered-users)
- [Authentication and authorization](#authentication-and-authorization)
- [Error handling](#error-handling)
- [Development roadmap](#development-roadmap)

---

## Overview

The Booking Platform frontend is a Single Page Application (SPA)
built with React and TypeScript.

The application communicates with a Spring Boot backend through
REST APIs and is designed to support user registration,
authentication, property management, bookings and administrative
operations.

The frontend and backend are developed independently and communicate
through HTTP requests using JSON payloads.

---

## Technical stack

| Technology | Purpose |
|------------|---------|
| React 19 | User interface |
| TypeScript | Static typing |
| Vite 8 | Development server and build tool |
| React Router 7 | Client-side routing |
| Tailwind CSS 4 | Styling and design system |
| Axios | HTTP client |
| React Hook Form | Form management |
| Zod | Schema validation |
| TanStack Query | Server state management (planned) |
| Lucide React | Icons |
| Plus Jakarta Sans | Typography |
| ESLint | Code quality |
| Prettier | Code formatting |

---

## Local development environment

### Services

| Service | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI specification | http://localhost:8080/v3/api-docs |
| PostgreSQL | localhost:5432 |

### Start the backend

From the repository root, using the local Docker Compose
configuration with the backend service enabled:

```bash
docker compose up -d
```

Check the running containers:

```bash
docker compose ps
```

### Start the frontend

From the repository root:

```bash
cd frontend
npm ci
npm run dev
```

The application is available at:

http://localhost:5173

### Available frontend commands

| Command | Description |
|---------|-------------|
| `npm ci` | Install dependencies from the lock file |
| `npm run dev` | Start the development server |
| `npm run build` | Create a production build |
| `npm run lint` | Run ESLint checks |
| `npm run preview` | Preview the production build |

---

## Frontend architecture

The frontend follows a feature-based architecture.

Shared components, application pages, business logic and API
services are organized into separate directories.

### Project structure

```text
frontend/
├── public/
├── src/
│   ├── assets/
│   │   └── images/
│   ├── components/
│   │   ├── layout/
│   │   ├── shared/
│   │   └── ui/
│   ├── features/
│   │   └── auth/
│   │       ├── components/
│   │       ├── schemas/
│   │       ├── services/
│   │       └── types/
│   ├── pages/
│   ├── routes/
│   ├── services/
│   ├── styles/
│   │   ├── base.css
│   │   ├── components.css
│   │   ├── theme.css
│   │   └── utilities.css
│   ├── App.tsx
│   ├── index.css
│   └── main.tsx
├── package.json
├── package-lock.json
└── vite.config.ts
```

### Directory responsibilities

| Directory | Responsibility |
|-----------|----------------|
| `assets/` | Images and static resources |
| `components/ui/` | Reusable UI components |
| `components/layout/` | Shared page layouts |
| `components/shared/` | Shared application components |
| `features/` | Feature-specific business logic |
| `pages/` | Route-level page components |
| `routes/` | Application routing |
| `services/` | Shared HTTP client and API configuration |
| `styles/` | Global styles and design tokens |

### Styling architecture

The application uses Tailwind CSS v4 with CSS-based configuration.

| File | Responsibility |
|------|----------------|
| `index.css` | Main stylesheet and imports |
| `theme.css` | Colors, typography, spacing and design tokens |
| `base.css` | Global HTML element styles |
| `components.css` | Reusable component styles |
| `utilities.css` | Custom utility classes |

The design system centralizes visual properties to maintain
consistency across the application.

---

## Frontend routes

### Status definitions

| Status | Description |
|--------|-------------|
| Implemented | Frontend functionality has been implemented |
| UI ready | User interface is implemented and awaiting API integration |
| In progress | Development is ongoing |
| Planned | Development has not started yet |
| Pending verification | Implementation requires integration testing |

### Routes overview

| Route | Page | Access | Frontend status | API integration |
|-------|------|--------|-----------------|-----------------|
| `/` | Homepage | Public | Implemented | Not required |
| `/register` | User registration | Public | Implemented | Pending verification |
| `/login` | User login | Public | UI ready | Pending |
| `/admin` | Admin dashboard | Admin | Planned | Pending |
| `/admin/users` | Registered users | Admin | Planned | Pending |
| `*` | Page not found | Public | Implemented | Not required |

### Homepage

| Property | Value |
|----------|-------|
| Route | `/` |
| Page | `HomePage` |
| Access | Public |
| Status | Implemented |

#### Features

- Application branding.
- Navigation to the login page.
- Navigation to the registration page.
- Responsive layout.

### Registration page

| Property | Value |
|----------|-------|
| Route | `/register` |
| Page | `RegisterPage` |
| Layout | `AuthLayout` |
| Form | `RegisterForm` |
| Access | Public |
| Status | Implemented |

#### Features

- User registration form.
- Client-side validation.
- Password confirmation.
- Password visibility toggle.
- Optional phone number.
- Loading state.
- Error and success feedback.
- Navigation to the login page.
- Responsive layout.

### Login page

| Property | Value |
|----------|-------|
| Route | `/login` |
| Page | `LoginPage` |
| Layout | `AuthLayout` |
| Form | `LoginForm` |
| Access | Public |
| Status | UI ready |

#### Features

- Email and password fields.
- Client-side validation.
- Password visibility toggle.
- Loading state support.
- Error feedback support.
- Navigation to the registration page.
- Responsive layout.

The login submission is currently disabled until the authentication
API contract is available and the login handler is connected.

### Admin dashboard

| Property | Value |
|----------|-------|
| Route | `/admin` |
| Page | `AdminDashboardPage` (proposed) |
| Access | Admin |
| Status | Planned |

#### Planned features

- Administrative dashboard.
- Navigation to registered users.
- Role-based route protection.
- Logout functionality.

### Registered users

| Property | Value |
|----------|-------|
| Route | `/admin/users` |
| Page | `AdminUsersPage` (proposed) |
| Access | Admin |
| Status | Planned |

#### Planned features

- Display registered users.
- Display user account status.
- Loading and error states.
- Empty state handling.
- Pagination, subject to API support.

### Page not found

| Property | Value |
|----------|-------|
| Route | `*` |
| Page | `NotFoundPage` |
| Access | Public |
| Status | Implemented |

#### Features

- Handle unknown frontend routes.
- Display a page not found message.
- Provide navigation back to the homepage.

---

## Shared UI components

The application uses reusable React components to reduce code
duplication and maintain visual consistency.

### UI components

| Component | Purpose |
|-----------|---------|
| `Button` | Configurable buttons with variants and loading states |
| `Input` | Text inputs with labels and validation errors |
| `PasswordInput` | Password field with visibility toggle |
| `Alert` | Success, error, warning and information messages |
| `Spinner` | Loading indicator |

### Shared components

| Component | Purpose |
|-----------|---------|
| `Logo` | Application branding and homepage navigation |

### Layout components

| Component | Purpose |
|-----------|---------|
| `AuthLayout` | Shared layout for registration and login pages |

### Component capabilities

- Light and dark form variants.
- Consistent validation feedback.
- Configurable button variants and sizes.
- Loading and disabled states.
- Accessible labels and error descriptions.
- React Hook Form compatibility.
- Responsive design.

---

## API configuration

### HTTP client

The application uses a shared Axios instance.

File:

`frontend/src/services/api.ts`

### Configuration

| Property | Value |
|----------|-------|
| HTTP client | Axios |
| Base URL | `/api` |
| Content-Type | `application/json` |
| Development proxy | `http://localhost:8080` |
| Authentication | JWT Bearer token (planned) |

### Development proxy

During local development, Vite forwards requests starting with
`/api` to the Spring Boot backend.

| Frontend request | Backend destination |
|------------------|---------------------|
| `/api/users` | `http://localhost:8080/api/users` |

The Axios instance already includes `/api` in its base URL.

Example:

```ts
api.post('/users', payload)
```

The resulting request is forwarded to:

```text
POST http://localhost:8080/api/users
```

The production API destination must be configured according to
the deployment environment.

### API integration overview

| Feature | Method | Endpoint | Authentication | Status |
|---------|--------|----------|----------------|--------|
| User registration | POST | `/api/users` | Public, to verify | Pending verification |
| User login | POST (expected) | TBD | Public | Pending |
| Get registered users | GET (expected) | TBD | Admin | Planned |

TBD indicates that the API contract must be confirmed through
Swagger before integration.

---

## API endpoints

### User registration

Creates a new user account.

#### Endpoint details

| Property | Value |
|----------|-------|
| Method | POST |
| Endpoint | `/api/users` |
| Content-Type | `application/json` |
| Frontend route | `/register` |
| Frontend service | `registerUser()` |
| Authentication | Expected public access |
| Integration status | Pending verification |

#### Related frontend files

| File | Responsibility |
|------|----------------|
| `pages/RegisterPage.tsx` | Registration page |
| `features/auth/components/RegisterForm.tsx` | Registration form |
| `features/auth/schemas/registerSchema.ts` | Validation schema |
| `features/auth/services/authService.ts` | API request |
| `features/auth/types/auth.types.ts` | TypeScript interfaces |

#### Request body

```json
{
  "firstName": "Mario",
  "lastName": "Rossi",
  "email": "mario@example.com",
  "password": "Password123!",
  "phone": "+393331234567"
}
```

#### Request fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `firstName` | string | Yes | User first name |
| `lastName` | string | Yes | User last name |
| `email` | string | Yes | User email address |
| `password` | string | Yes | User password |
| `phone` | string | No | User phone number |

#### Client-side fields

| Field | Type | Required | Sent to backend |
|-------|------|----------|-----------------|
| `confirmPassword` | string | Yes | No |

Password confirmation is validated exclusively on the frontend.

#### Success response

HTTP `201 Created`

```json
{
  "id": 1,
  "firstName": "Mario",
  "lastName": "Rossi",
  "email": "mario@example.com",
  "phone": "+393331234567",
  "userStatus": "ACTIVE",
  "hostStatus": "PENDING",
  "createdAt": "2026-12-21T15:29:50.562Z"
}
```

#### Response fields

| Field | Type | Description |
|-------|------|-------------|
| `id` | number | Unique user identifier |
| `firstName` | string | User first name |
| `lastName` | string | User last name |
| `email` | string | User email address |
| `phone` | string or null | User phone number |
| `userStatus` | string | User account status |
| `hostStatus` | string or null | Host application status |
| `createdAt` | string | Account creation timestamp |

#### Response codes

| Code | Description | Frontend behavior |
|------|-------------|-------------------|
| `201` | User created successfully | Display success feedback |
| `400` | Invalid registration data | Display validation feedback |
| `409` | Email or phone already exists | Display conflict message |
| `5xx` | Server error | Display generic error message |

#### Frontend behavior

- Validate registration data before submission.
- Validate password confirmation on the client.
- Exclude password confirmation from the request body.
- Exclude empty optional phone values.
- Disable submission while the request is in progress.
- Display validation and conflict errors.
- Display success feedback after registration.
- Provide navigation to the login page.

#### Pending verification

- End-to-end registration testing.
- Actual error response structure.
- Backend validation constraints.
- Registration access without authentication.
- Default account and host status values.

---

### User login

Authenticates an existing user and obtains an access token.

The authentication API is currently under development.

#### Endpoint details

| Property | Value |
|----------|-------|
| Method | POST (expected) |
| Endpoint | TBD |
| Content-Type | `application/json` (expected) |
| Frontend route | `/login` |
| Frontend service | `loginUser()` (planned) |
| Authentication | Public |
| Frontend status | UI ready |
| Integration status | Pending |

#### Related frontend files

| File | Responsibility |
|------|----------------|
| `pages/LoginPage.tsx` | Login page |
| `features/auth/components/LoginForm.tsx` | Login form |
| `features/auth/schemas/loginSchema.ts` | Validation schema |
| `features/auth/services/authService.ts` | Planned API request |
| `features/auth/types/auth.types.ts` | TypeScript interfaces |

#### Expected request body

The following payload is provisional and must be confirmed
through Swagger.

```json
{
  "email": "mario@example.com",
  "password": "Password123!"
}
```

#### Request fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `email` | string | Yes | Registered email address |
| `password` | string | Yes | Account password |

#### Client-side validation

| Field | Validation |
|-------|------------|
| `email` | Required and valid email format |
| `password` | Required |

#### Success response

Pending backend API specification.

The following information must be confirmed:

- Access token property name.
- Token type and expiration.
- User identifier.
- User profile information, if provided.
- User roles or authorities.
- Refresh token support, if available.
- Token delivery mechanism.

#### Expected response codes

The following codes represent provisional frontend handling.

| Code | Description | Frontend behavior |
|------|-------------|-------------------|
| `200` | Authentication successful | Initialize authenticated session |
| `400` | Invalid request | Display validation feedback |
| `401` | Invalid credentials | Display authentication error |
| `403` | Access denied | Display access denied message |
| `429` | Too many requests | Ask the user to retry later |
| `5xx` | Server error | Display generic error message |

#### Implemented frontend behavior

- Validate email and password.
- Toggle password visibility.
- Display validation errors.
- Provide loading state support.
- Provide authentication error handling.
- Navigate to registration.
- Disable submission until the login handler is configured.

#### Planned frontend behavior

- Submit credentials to the authentication endpoint.
- Initialize the authenticated session.
- Handle access token expiration.
- Load authenticated user information.
- Redirect users according to their assigned roles.
- Handle authentication failures.
- Support logout.

---

### Get registered users

Retrieves registered users for administrative purposes.

#### Endpoint details

| Property | Value |
|----------|-------|
| Method | GET (expected) |
| Endpoint | TBD |
| Frontend route | `/admin/users` |
| Authentication | Required |
| Required role | `ADMIN` |
| Integration status | Planned |

#### Request parameters

Pending backend API specification.

#### Success response

Pending backend API specification.

The frontend requires the following information to display
the registered users table.

| Field | Description |
|-------|-------------|
| `id` | Unique user identifier |
| `firstName` | User first name |
| `lastName` | User last name |
| `email` | User email address |
| `userStatus` | User account status |
| `createdAt` | Registration date |

Additional fields will depend on the backend response.

#### Planned frontend behavior

- Restrict access to administrators.
- Retrieve registered users.
- Display users in a responsive table.
- Display loading feedback.
- Handle empty results.
- Handle authorization errors.
- Support pagination if provided by the backend.

---

## Authentication and authorization

### Authentication strategy

The application is designed to use JSON Web Tokens (JWT)
with asymmetric RSA signing.

Backend implementation and frontend integration are in progress.

### Expected authentication flow

1. The user submits login credentials.
2. The backend validates the credentials.
3. The backend generates a JWT signed with its RSA private key.
4. The frontend receives the authentication result.
5. The frontend includes the access token in protected API requests.
6. The backend validates the token signature and expiration.
7. The backend verifies the permissions required by the endpoint.
8. The backend returns the requested resource or an authorization error.

### Authorization header

Protected API requests are expected to use the following HTTP header.

```http
Authorization: Bearer <access_token>
```

### User roles

| Role | Description |
|------|-------------|
| `USER` | Standard registered user |
| `HOST` | Property owner or accommodation manager |
| `ADMIN` | Platform administrator |

A user may have multiple roles.

### Planned route permissions

| Route | Anonymous | USER | HOST | ADMIN |
|-------|-----------|------|------|-------|
| `/` | Yes | Yes | Yes | Yes |
| `/register` | Yes | Yes | Yes | Yes |
| `/login` | Yes | Yes | Yes | Yes |
| `/admin` | No | No | No | Yes |
| `/admin/users` | No | No | No | Yes |

Users with multiple roles inherit the permissions associated
with their assigned roles.

### Planned authentication components

| Component or service | Responsibility |
|----------------------|----------------|
| `AuthProvider` | Manage authentication state |
| `useAuth` | Provide access to authentication context |
| `ProtectedRoute` | Restrict routes to authenticated users |
| `RoleRoute` | Restrict routes according to user roles |
| `authService` | Handle authentication API requests |
| Axios request interceptor | Attach access tokens to protected requests |
| Axios response interceptor | Handle expired or invalid sessions |

### Security considerations

- RSA private keys must remain on the backend.
- Backend secrets must never be exposed to the frontend.
- Passwords must never be stored in frontend application state after authentication.
- Credentials and access tokens must never be logged.
- Sensitive environment variables must never be committed to Git.
- Token storage and refresh strategies must be agreed upon before integration.
- Frontend route guards provide navigation restrictions.
- Backend authorization must be enforced independently for every protected endpoint.

---

## Error handling

The frontend provides consistent feedback through shared
UI components and feature-specific error handling.

### HTTP error handling strategy

| HTTP status | Meaning | Expected frontend behavior |
|-------------|---------|----------------------------|
| `400` | Bad request | Display validation feedback |
| `401` | Unauthorized | Handle invalid credentials or expired session |
| `403` | Forbidden | Display access denied feedback |
| `404` | Not found | Display resource not found feedback |
| `409` | Conflict | Display conflict information |
| `422` | Unprocessable content | Display validation feedback |
| `429` | Too many requests | Ask the user to retry later |
| `500` | Internal server error | Display generic error feedback |
| `503` | Service unavailable | Display service unavailable feedback |

Actual response codes depend on the individual endpoint contract.

### Network errors

The frontend should handle:

- Backend service unavailable.
- Network connection failure.
- Request timeout.
- Unexpected response format.

### Validation errors

Client-side validation is managed through React Hook Form and Zod.

Server-side validation remains authoritative.

The final mapping of backend validation errors to individual
form fields depends on the backend error response specification.

---

## Development roadmap

### Frontend foundation

- [x] Initialize React and TypeScript project.
- [x] Configure Vite.
- [x] Configure Tailwind CSS v4.
- [x] Configure ESLint.
- [x] Install frontend dependencies.
- [x] Configure client-side routing.
- [x] Configure shared Axios client.
- [x] Configure development API proxy.
- [x] Define global design tokens.
- [x] Implement reusable UI components.
- [x] Implement shared authentication layout.

### Public pages

- [x] Implement homepage.
- [x] Implement registration page.
- [x] Implement registration form validation.
- [x] Implement registration API client.
- [ ] Verify registration API integration.
- [x] Implement login page UI.
- [x] Implement login form validation.
- [x] Implement page not found.

### Authentication

- [ ] Confirm authentication API contract.
- [ ] Implement login API integration.
- [ ] Define token storage strategy.
- [ ] Implement authentication context.
- [ ] Implement authenticated user state.
- [ ] Implement Axios authentication interceptors.
- [ ] Implement protected routes.
- [ ] Implement role-based navigation.
- [ ] Implement session expiration handling.
- [ ] Implement logout.

### Administration

- [ ] Implement admin dashboard.
- [ ] Confirm registered users API contract.
- [ ] Implement registered users table.
- [ ] Integrate registered users API.
- [ ] Implement admin route protection.

### Quality assurance

- [ ] Verify responsive layouts.
- [ ] Verify frontend and backend integration.
- [ ] Verify authentication and authorization flows.
- [ ] Implement component tests.
- [ ] Implement end-to-end tests.
- [ ] Configure a staging environment.