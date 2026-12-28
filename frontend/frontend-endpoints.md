# Frontend Routes and API Integration

## Overview

This document describes the frontend routes, REST API integrations,
authentication requirements and expected application behavior
for the Booking Platform.

## Local development environment

| Service | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI | http://localhost:8080/v3/api-docs |

The current backend configuration requires authentication
to access the OpenAPI specification.

## Frontend routes

| Route | Page | Access | Status |
|-------|------|--------|--------|
| `/` | HomePage | Public | Implemented |
| `/register` | RegisterPage | Public | Implemented |
| `/login` | LoginPage | Public | Implemented |
| `/admin` | AdminDashboardPage | Admin | Planned |
| `/admin/users` | AdminUsersPage | Admin | Planned |
| `*` | NotFoundPage | Public | Implemented |

## API integration overview

| Method | Endpoint | Feature | Frontend status |
|--------|----------|---------|-----------------|
| POST | `/api/users` | Registration | Integrated |
| POST | `/api/auth/login` | Login | Integrated |
| GET | `/api/auth/me` | Current user | Integrated |
| GET | `/api/users` | Registered users | Planned |
| GET | `/api/users/{id}` | User details | Planned |
| GET | `/api/users/by-email` | Search by email | Planned |
| GET | `/api/users/by-phone` | Search by phone | Planned |
| GET | `/api/users/by-role/{roleName}` | Filter by role | Planned |
| GET | `/api/users/by-user-status/{userStatus}` | Filter by account status | Planned |
| GET | `/api/users/by-host-status/{hostStatus}` | Filter by host status | Planned |
| POST | `/api/users/{id}/host-request` | Request host upgrade | Planned |
| POST | `/api/users/{id}/roles/{roleName}` | Assign role | Planned |
| PATCH | `/api/users/{id}/first-name` | Update first name | Planned |
| PATCH | `/api/users/{id}/last-name` | Update last name | Planned |
| PATCH | `/api/users/{id}/email` | Update email | Planned |
| PATCH | `/api/users/{id}/phone` | Update phone | Planned |
| PATCH | `/api/users/{id}/user-status` | Update account status | Planned |
| PATCH | `/api/users/{id}/host-status` | Update host status | Planned |
| DELETE | `/api/users/{id}` | Delete account | Planned |

---

## 1. User registration

Creates a new user account.

### Endpoint details

| Property | Value |
|----------|-------|
| Method | POST |
| Endpoint | `/api/users` |
| Content-Type | application/json |
| Authentication | Public |
| Frontend route | `/register` |
| Service | `registerUser()` |
| Status | Integrated |

### Request body

```json
{
  "firstName": "Mario",
  "lastName": "Rossi",
  "email": "mario@example.com",
  "password": "ExamplePassword123!",
  "phone": "+393331234567"
}
```

### Request fields

| Field | Type | Required | Constraints |
|-------|------|----------|-------------|
| firstName | string | Yes | Maximum 100 characters |
| lastName | string | Yes | Maximum 100 characters |
| email | string | Yes | Valid email, maximum 255 characters |
| password | string | Yes | Minimum 8 characters |
| phone | string | No | Maximum 30 characters |

Password confirmation is validated on the client and excluded
from the request body.

### Success response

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

### Response codes

| Code | Description |
|------|-------------|
| 201 | User created successfully |
| 400 | Invalid registration data |
| 409 | Email or phone already exists |

### Frontend behavior

- Validate registration data.
- Validate password confirmation.
- Prevent duplicate submissions.
- Display validation and conflict errors.
- Display registration success feedback.
- Provide navigation to login.

---

## 2. User login

Authenticates an existing user and creates an authenticated
frontend session.

### Endpoint details

| Property | Value |
|----------|-------|
| Method | POST |
| Endpoint | `/api/auth/login` |
| Content-Type | application/json |
| Authentication | Public |
| Frontend route | `/login` |
| Service | `loginUser()` |
| Status | Integrated |

### Request body

```json
{
  "email": "mario@example.com",
  "password": "ExamplePassword123!"
}
```

### Request fields

| Field | Type | Required | Constraints |
|-------|------|----------|-------------|
| email | string | Yes | Valid email, maximum 255 characters |
| password | string | Yes | Minimum 8 characters |

### Success response

HTTP `200 OK`

```json
{
  "accessToken": "<JWT_ACCESS_TOKEN>",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": 1,
    "firstName": "Mario",
    "lastName": "Rossi",
    "email": "mario@example.com",
    "phone": "+393331234567",
    "userStatus": "ACTIVE",
    "hostStatus": null,
    "createdAt": "2026-12-21T15:29:50.562Z"
  }
}
```

### Response fields

| Field | Type | Description |
|-------|------|-------------|
| accessToken | string | Signed JWT |
| tokenType | string | Bearer |
| expiresIn | number | Token lifetime in seconds |
| user | UserResponse | User information |

### Frontend behavior

- Validate credentials.
- Submit login request.
- Decode JWT payload.
- Extract authorities.
- Calculate session expiration.
- Initialize the authenticated Axios client.
- Retrieve the current user.
- Initialize the global authentication state.
- Redirect to the homepage.

### Error handling

| Code | Expected frontend behavior |
|------|----------------------------|
| 400 | Display validation feedback |
| 401 | Display invalid credentials message |
| 403 | Display access denied message |
| 429 | Display retry later message |
| 5xx | Display generic authentication error |

---

## 3. Get current authenticated user

Retrieves the user associated with the current access token.

### Endpoint details

| Property | Value |
|----------|-------|
| Method | GET |
| Endpoint | `/api/auth/me` |
| Authentication | Bearer JWT |
| Service | `getCurrentUser()` |
| Status | Integrated |

### Request headers

```http
Authorization: Bearer <access_token>
```

The authorization header is automatically attached by
the authenticated Axios client.

### Success response

HTTP `200 OK`

```json
{
  "id": 1,
  "firstName": "Mario",
  "lastName": "Rossi",
  "email": "mario@example.com",
  "phone": "+393331234567",
  "userStatus": "ACTIVE",
  "hostStatus": null,
  "createdAt": "2026-12-21T15:29:50.562Z"
}
```

The `UserResponse` object does not contain user roles.

Roles are extracted from the JWT authorities claim and combined
with the user profile by the frontend.

---

## 4. JWT authentication

### Token configuration

| Property | Value |
|----------|-------|
| Authentication scheme | Bearer |
| Token format | JWT |
| Signing mechanism | RSA |
| Access token lifetime | 900 seconds |
| Refresh token | Not implemented |
| Frontend storage | In memory |

### JWT claims

| Claim | Description |
|-------|-------------|
| iss | Token issuer |
| sub | Token subject |
| exp | Expiration timestamp |
| iat | Issued-at timestamp |
| jti | Unique token identifier |
| authorities | User roles |

### Authorities example

```json
{
  "authorities": [
    "ADMIN",
    "HOST",
    "USER"
  ]
}
```

### Available roles

| Role | Description |
|------|-------------|
| USER | Registered user |
| HOST | Property owner or manager |
| ADMIN | Platform administrator |

Multiple roles can be assigned to the same user.

### User account statuses

| Status | Description |
|--------|-------------|
| ACTIVE | Active account |
| SUSPENDED | Suspended account |

### Host statuses

| Status | Description |
|--------|-------------|
| PENDING | Awaiting approval |
| APPROVED | Host request approved |
| REJECTED | Host request rejected |
| SUSPENDED | Host privileges suspended |
| null | No host status assigned |

---

## 5. Axios interceptors

### Public API client

Used for requests that do not require authentication.

- User registration
- User login

### Authenticated API client

Created during the authentication process.

Responsibilities:

- Automatically attach the JWT authorization header.
- Restrict authenticated requests to the configured API.
- Handle authentication failures.
- Handle permission failures.
- Remove interceptors when the session ends.

### HTTP response handling

| Status | Frontend behavior |
|--------|-------------------|
| 200 | Return response data |
| 201 | Return created resource |
| 204 | Complete operation without response data |
| 400 | Feature-specific validation feedback |
| 401 | End active authenticated session |
| 403 | Display permission denied notification |
| 404 | Feature-specific error handling |
| 409 | Display conflict feedback |
| 500 | Feature-specific error handling |

An unsuccessful public login request does not trigger
the global session expiration handler.

---

## 6. Session management

### Login

A frontend session contains:

- Access token
- Expiration timestamp
- Authenticated user
- User roles
- Authenticated HTTP client

### Manual logout

The frontend:

1. Removes the authenticated API interceptors.
2. Clears the active session.
3. Clears the authenticated user.
4. Redirects to `/login`.

### Automatic logout

The frontend monitors the JWT expiration timestamp.

When the token expires:

1. The active session is cleared.
2. The user is redirected to `/login`.
3. A session expiration notification is displayed.

### Known limitations

- Refresh tokens are not implemented.
- Full page reloads clear the in-memory session.
- Manual logout does not revoke the JWT on the server.
- Role changes may require a new login to obtain updated claims.

---

## 7. Registered users

### Endpoint details

| Property | Value |
|----------|-------|
| Method | GET |
| Endpoint | `/api/users` |
| Frontend route | `/admin/users` |
| Intended frontend access | ADMIN |
| Frontend status | Planned |

### Pagination parameters

| Parameter | Type | Description |
|-----------|------|-------------|
| page | number | Zero-based page index |
| size | number | Number of results per page |
| sort | string[] | Sorting criteria |

### Example request

```http
GET /api/users?page=0&size=10&sort=firstName,asc
```

### Expected response fields

| Field | Description |
|-------|-------------|
| content | Registered users |
| totalElements | Total number of users |
| totalPages | Total number of pages |
| number | Current page index |
| size | Current page size |
| first | First page indicator |
| last | Last page indicator |
| empty | Empty page indicator |

The backend authorization requirements must be verified
before completing the administrative UI.

---

## 8. Integration testing

| Scenario | Expected result |
|----------|-----------------|
| Valid registration | Account created |
| Duplicate email | Conflict feedback |
| Valid login | Authenticated session created |
| Invalid credentials | Authentication error |
| Authenticated profile request | User profile returned |
| Manual logout | Redirect to login |
| Expired JWT | Automatic logout |
| Unauthorized authenticated request | Session cleared |
| Forbidden request | Permission denied notification |
| Full page reload | In-memory session cleared |

## 9. Future integrations

- Administrative dashboard
- Registered users management
- Account status management
- Role assignment
- Host requests
- Host approval workflow
- User profile management
- Refresh token support