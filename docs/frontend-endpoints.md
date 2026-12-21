# Frontend Routes and API Integration

## Local development environment

| Service | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| Swagger | http://localhost:8080/swagger-ui/index.html |

## Frontend routes

| Route | Page | Access | Status |
|-------|------|--------|--------|
| / | Homepage | Public | Planned |
| /register | User registration | Public | Planned |
| /login | Login | Public | Planned |
| /admin | Admin dashboard | Admin | Planned |
| /admin/users | Registered users | Admin | Planned |

---

## API Endpoints

### User registration

Creates a new user account.

- Method: POST
- Endpoint: /api/users
- Content-Type: application/json
- Frontend route: /register
- Integration status: Pending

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

| Field | Type | Required |
|-------|------|----------|
| firstName | string | Yes |
| lastName | string | Yes |
| email | string | Yes |
| password | string | Yes |
| phone | string | No |

#### Success response

HTTP 201 Created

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

#### Response codes

| Code | Description |
|------|-------------|
| 201 | User created successfully |
| 400 | Invalid registration data |
| 409 | Email or phone already exists |

Error response structure and authentication requirements
are pending verification.

#### Frontend behavior

- Validate registration data before submission.
- Validate password confirmation on the client.
- Exclude password confirmation from the request body.
- Display validation and conflict errors.
- Redirect to login after successful registration.