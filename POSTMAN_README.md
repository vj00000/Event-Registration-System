# Postman Collections - Event Registration System

This directory contains separate Postman collections for each microservice in the Event Registration System.

## Collections

### 1. **User-Service.postman_collection.json**
**Port:** 8080 (or 9090)  
**Base URL:** `http://localhost:8080`

**Features:**
- User registration and login
- JWT token generation (stored automatically)
- User management (Admin only)
- Role management (promote/demote)
- Username and email validation

**Public Endpoints:**
- POST `/api/auth/login` - Login with credentials
- POST `/api/auth/register` - Register new user
- GET `/api/auth/check-username` - Check username availability  
- GET `/api/auth/check-email` - Check email availability

**Protected Endpoints (Admin only):**
- GET `/api/auth/users` - Get all users
- GET `/api/auth/users/{id}` - Get user by ID
- PUT `/api/auth/users/{id}/promote` - Promote to admin
- PUT `/api/auth/users/{id}/demote` - Demote from admin

---

### 2. **Event-Service.postman_collection.json**
**Port:** 8081  
**Base URL:** `http://localhost:8081`

**Features:**
- Browse events (public)
- Create and manage events (JWT required)
- Search and filter events
- Upcoming and available events

**Public Endpoints (No Auth):**
- GET `/api/events` - Get all events
- GET `/api/events/{id}` - Get event by ID
- GET `/api/events/upcoming` - Get upcoming events
- GET `/api/events/available` - Get events with capacity
- GET `/api/events/search?q=term` - Search events

**Protected Endpoints (JWT Required):**
- POST `/api/events` - Create new event
- PUT `/api/events/{id}` - Update event (Admin only)
- DELETE `/api/events/{id}` - Delete event (Admin only)
- GET `/api/events/my-events` - Get my created events

---

### 3. **Registration-Service.postman_collection.json**
**Port:** 8082  
**Base URL:** `http://localhost:8082`

**Features:**
- Register for events
- Manage registrations
- View event participants

**All Endpoints Require JWT:**
- GET `/api/registrations/my-registrations` - Get my registrations
- POST `/api/registrations/events/{eventId}` - Register for event
- DELETE `/api/registrations/{registrationId}` - Cancel registration
- GET `/api/registrations/events/{eventId}` - Get event registrations

---

## Environment Variables

Import `Event-Registration-System.postman_environment.json` to use these variables:

| Variable | Default Value | Description |
|----------|--------------|-------------|
| `userServiceUrl` | `http://localhost:8080` | User Service base URL |
| `eventServiceUrl` | `http://localhost:8081` | Event Service base URL |
| `registrationServiceUrl` | `http://localhost:8082` | Registration Service base URL |
| `jwtToken` | *(auto-filled)* | JWT token from login |
| `eventId` | `1` | Event ID for testing |
| `registrationId` | `1` | Registration ID for testing |
| `targetUserId` | `2` | User ID for admin operations |

---

## Quick Start Guide

### Step 1: Import Collections and Environment
1. Open Postman
2. Import all three collection files
3. Import the environment file
4. Select "Event Registration System - Microservices" environment

### Step 2: Get JWT Token
1. Open **User Service** collection
2. Run **Authentication → Login** request
3. JWT token will be automatically stored in environment variable

### Step 3: Test Services

**User Service:**
```
1. Login → stores JWT token
2. Register new user
3. Get All Users (requires admin)
```

**Event Service:**
```
1. Get All Events (no auth needed)
2. Create Event (uses stored JWT token)
3. Get Upcoming Events
```

**Registration Service:**
```
1. Get My Registrations (uses stored JWT token)
2. Register for Event (use eventId from environment)
3. View Event Registrations
```

---

## Testing Workflow

### Complete End-to-End Test:

1. **User Service - Login**
   - Run `Authentication → Login`
   - Verify JWT token is stored

2. **Event Service - Create Event**
   - Run `Protected Endpoints → Create Event`
   - Verify event is created and ID is stored

3. **Event Service - Browse Events**
   - Run `Public Endpoints → Get All Events`
   - Verify your created event appears

4. **Registration Service - Register**
   - Run `My Registrations → Register for Event`
   - Verify registration is successful

5. **Registration Service - View Registrations**
   - Run `My Registrations → Get My Registrations`
   - Verify your registration appears

---

## Authentication Flow

```mermaid
sequenceDiagram
    participant User
    participant UserService
    participant EventService
    participant RegService
    
    User->>UserService: POST /api/auth/login
    UserService-->>User: JWT Token
    Note over User: Token stored automatically
    
    User->>EventService: POST /api/events (+ JWT)
    EventService->>EventService: Validate JWT
    EventService-->>User: Event Created
    
    User->>RegService: POST /api/registrations/events/1 (+ JWT)
    RegService->>RegService: Validate JWT
    RegService-->>User: Registration Success
```

---

## Troubleshooting

### JWT Token Not Working
- Make sure you ran **User Service → Login** first
- Check that `jwtToken` variable is populated in environment
- Token expires after 24 hours - login again if needed

### 403 Forbidden Errors
- Ensure JWT token is present: `{{jwtToken}}`
- For admin operations, ensure user has `ROLE_ADMIN`
- Check that Authorization header is set to Bearer token

### Service Not Running
```bash
# Check if services are running
lsof -ti:8080  # User Service
lsof -ti:8081  # Event Service
lsof -ti:8082  # Registration Service

# Start services
cd user-service && mvn spring-boot:run
cd event-service && mvn spring-boot:run --server.port=8081
cd registration-service && mvn spring-boot:run --server.port=8082
```

---

## Notes

- **Auto Token Storage**: Login and Register requests automatically store JWT tokens
- **Auto ID Storage**: Create Event and Register requests store IDs for subsequent requests
- **Test Scripts**: All requests include Postman test scripts for validation
- **Environment Variables**: Use `{{variableName}}` syntax to reference environment variables

---

## API Documentation

For complete API documentation, see [README.md](../README.md)

For JWT security implementation details, see [walkthrough.md](../.gemini/antigravity/brain/9b669e70-f051-4976-887a-a336d285c28e/walkthrough.md)
