# Booking Platform — Frontend

A modern and responsive frontend application for a booking
management platform, built with React, TypeScript and Tailwind CSS.

The application communicates with a Spring Boot REST API and
provides user registration, JWT authentication, session management
and role-based user interface capabilities.

## Table of contents

- [Features](#features)
- [Technical stack](#technical-stack)
- [Getting started](#getting-started)
- [Environment configuration](#environment-configuration)
- [Available scripts](#available-scripts)
- [Project structure](#project-structure)
- [Architecture](#architecture)
- [Authentication](#authentication)
- [Design system](#design-system)
- [API integration](#api-integration)
- [Development workflow](#development-workflow)
- [Roadmap](#roadmap)

## Features

### Implemented

- Responsive application layout
- User registration
- JWT-based authentication
- Client-side form validation
- Global authentication state
- User role management for UI rendering
- Automatic session expiration
- Manual logout
- Axios request and response interceptors
- Centralized authentication error handling
- Reusable UI components
- Shared authentication layout
- Centralized design system
- Environment-based API configuration

### Planned

- Protected routes
- Administrative dashboard
- User management
- User profile management
- Host management
- Property search
- Property management
- Booking management
- Payment integration
- Reviews and ratings
- Notifications

## Technical stack

| Technology | Purpose |
|-----------|---------|
| React 19 | User interface |
| TypeScript 6 | Static typing |
| Vite 8 | Development server and production builds |
| React Router 7 | Client-side routing |
| Tailwind CSS 4 | Styling and design system |
| Axios | HTTP communication |
| React Hook Form | Form management |
| Zod | Runtime schema validation |
| jwt-decode | JWT payload decoding |
| TanStack Query | Server state management (planned) |
| Lucide React | Icons |
| Plus Jakarta Sans | Typography |
| ESLint | Code quality |
| Prettier | Code formatting |

## Getting started

### Prerequisites

- A Node.js version compatible with the project's Vite release
- npm
- Git
- Running Spring Boot backend
- PostgreSQL database configured for the backend

### Clone the repository

```bash
git clone https://github.com/cristopher92/Project-Booking-Platform-.git
```

### Navigate to the frontend directory

```bash
cd Project-Booking-Platform-/frontend
```

### Install dependencies

```bash
npm ci
```

### Configure environment variables

```bash
cp .env.example .env.local
```

### Start the development server

```bash
npm run dev
```

The application is available at:

http://localhost:5173

The backend must be running to use registration and authentication
features.

## Environment configuration

Frontend environment variables are managed through Vite.

Create a `.env.local` file in the frontend directory.

```env
VITE_API_URL=http://localhost:8080/api
```

### Available variables

| Variable | Description | Default |
|----------|-------------|---------|
| `VITE_API_URL` | Backend API base URL | `/api` |

When `VITE_API_URL` is omitted, the application falls back to
the relative `/api` path.

The Vite development proxy can forward these requests to the
local backend.

### Security

Variables prefixed with `VITE_` are exposed to the client.

Never store sensitive information in frontend environment variables.

This includes:

- Database credentials
- JWT signing keys
- Private API keys
- Access tokens
- Backend secrets

Local environment files must remain excluded from version control.

## Available scripts

All commands must be executed from the frontend directory.

| Command | Description |
|---------|-------------|
| `npm ci` | Install dependencies from the lock file |
| `npm run dev` | Start the development server |
| `npm run build` | Type-check and create a production build |
| `npm run lint` | Run ESLint checks |
| `npm run preview` | Preview the production build |

## Project structure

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
│   │   ├── auth/
│   │   │   ├── components/
│   │   │   ├── context/
│   │   │   ├── hooks/
│   │   │   ├── schemas/
│   │   │   ├── services/
│   │   │   └── types/
│   │   └── users/
│   │       └── types/
│   ├── pages/
│   ├── routes/
│   ├── services/
│   ├── styles/
│   ├── types/
│   ├── App.tsx
│   ├── main.tsx
│   └── index.css
├── .env.example
├── package.json
├── package-lock.json
├── tsconfig.json
└── vite.config.ts
```

## Architecture

The application follows a feature-based architecture.

Each feature groups its own components, services, validation
schemas, hooks and TypeScript definitions.

### Directory responsibilities

| Directory | Responsibility |
|-----------|----------------|
| `assets/` | Static resources and images |
| `components/ui/` | Reusable UI components |
| `components/layout/` | Shared page layouts |
| `components/shared/` | Shared application components |
| `features/` | Feature-specific business logic |
| `pages/` | Route-level page components |
| `routes/` | Application routing |
| `services/` | HTTP clients and interceptors |
| `styles/` | Global styles and design tokens |
| `types/` | Shared TypeScript definitions |

### Architectural principles

- Separation of concerns
- Component reusability
- Centralized authentication state
- Typed API contracts
- Centralized HTTP configuration
- Runtime validation
- Responsive design

## Authentication

The application uses JWT-based authentication integrated
with Spring Security.

### Authentication flow

1. The user submits login credentials.
2. The frontend calls `POST /api/auth/login`.
3. The backend validates the credentials.
4. The backend returns a JWT and user information.
5. The frontend decodes the JWT payload.
6. User authorities and expiration are extracted.
7. An authenticated Axios client is created.
8. The frontend calls `GET /api/auth/me`.
9. The authenticated user is stored in the React Context.
10. The user is redirected to the homepage.

### Authentication components

| Component | Responsibility |
|-----------|----------------|
| `AuthContext` | Authentication context definition |
| `AuthProvider` | Global session management |
| `useAuth` | Access to authentication state |
| `authService` | Authentication API requests |
| `tokenService` | JWT decoding and expiration utilities |
| `AuthNotification` | Authentication feedback |
| `apiInterceptors` | Authorization headers and HTTP error handling |

### Session management

- Access tokens are stored in memory.
- The current backend token lifetime is 15 minutes.
- Session expiration triggers automatic logout.
- Manual logout clears the frontend session.
- A full page reload requires authentication again.
- Refresh tokens are not currently supported.
- Server-side token revocation is not currently implemented
  through a frontend logout endpoint.

### User roles

The backend provides roles through the JWT `authorities` claim.

Example:

```json
{
  "authorities": [
    "ADMIN",
    "HOST",
    "USER"
  ]
}
```

A user may have multiple roles.

Frontend role checks control interface visibility and navigation.

The backend remains responsible for authorization and token
signature verification.

### Using the authentication hook

```tsx
import { useAuth } from '../features/auth/hooks/useAuth'

export default function UserGreeting() {
  const { user, isAuthenticated } = useAuth()

  if (!isAuthenticated) {
    return null
  }

  return <p>Welcome, {user?.firstName}</p>
}
```

## Design system

The application uses Tailwind CSS v4 with centralized
CSS-based configuration.

| File | Responsibility |
|------|----------------|
| `index.css` | Main stylesheet and imports |
| `theme.css` | Colors, typography and design tokens |
| `base.css` | Global HTML element styles |
| `components.css` | Shared component styles |
| `utilities.css` | Custom utility classes |

### Reusable components

- Button
- Input
- PasswordInput
- Alert
- Spinner
- Logo
- AuthLayout

## API integration

The application uses separate Axios clients for public
and authenticated requests.

### Public requests

Used for registration and login.

```ts
await publicApi.post('/auth/login', credentials)
```

### Authenticated requests

The authenticated client automatically attaches the JWT
through a request interceptor.

```ts
await api.get('/auth/me')
```

### Response handling

| Status | Behavior |
|--------|----------|
| 400 | Form validation feedback |
| 401 | End active authenticated session when applicable |
| 403 | Display permission denied notification |
| 409 | Display conflict feedback |
| 5xx | Feature-specific error handling |

Detailed API documentation is available in
[Frontend Routes and API Integration](../docs/frontend-endpoints.md).

## Development workflow

The project follows a feature branch workflow.

1. Create a feature branch from the latest main branch.
2. Implement the functionality.
3. Run lint and build checks.
4. Test the affected features.
5. Commit and push changes.
6. Open a Pull Request.
7. Review and merge approved changes.

### Branch naming examples

```text
feature/admin-dashboard
feature/user-management
feature/user-profile
fix/login-validation
refactor/authentication
```

### Quality checks

Before opening a Pull Request, run:

```bash
npm run lint
npm run build
```

## Roadmap

### Phase 1 — Frontend foundation and authentication

- [x] Project initialization
- [x] Design system
- [x] Reusable UI components
- [x] User registration
- [x] JWT authentication
- [x] Global authentication state
- [x] Session expiration
- [x] Axios interceptors

### Phase 2 — Administration

- [ ] Protected routes
- [ ] Role-based navigation
- [ ] Admin dashboard
- [ ] Registered users table
- [ ] Pagination and filtering
- [ ] User account management

### Phase 3 — Booking platform

- [ ] Property management
- [ ] Property search
- [ ] Availability management
- [ ] Booking management
- [ ] Payment integration
- [ ] Reviews and notifications

### Infrastructure

- [ ] Automated frontend tests
- [ ] Continuous integration
- [ ] Staging environment
- [ ] Production deployment