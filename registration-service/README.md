# Registration Service

Event registration management microservice with capacity control and user tracking.

**Port:** 8082  
**Base URL:** `http://localhost:8082`

## Overview

Registration Service manages all event registrations, enforces capacity limits, prevents duplicate registrations, and provides registration history. All endpoints require JWT authentication.

## Features

- ✅ Register for events
- ✅ Cancel registrations
- ✅ View personal registration history
- ✅ View event participant lists
- ✅ Capacity enforcement
- ✅ Duplicate registration prevention
- ✅ Automatic capacity updates

## Security Model

**All endpoints require JWT authentication** from User Service.

| Endpoint | Role Requirement |
|----------|------------------|
| All `/api/registrations/*` | USER or ADMIN |

## Architecture

```
┌─────────────────────────────────────────┐
│     Registration Service (8082)         │
├─────────────────────────────────────────┤
│  Controllers                            │
│  ├── RegistrationController             │
│  Security                               │
│  ├── JwtUtil (validates tokens)         │
│  ├── JwtAuthenticationFilter            │
│  └── SecurityConfig                     │
│  Services                               │
│  └── RegistrationService                │
│  Repositories                           │
│  └── RegistrationRepository             │
└─────────────────────────────────────────┘
```

## Quick Start

### Run the Service

```bash
cd registration-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8082"
```

### Verify It's Running

```bash
# Get JWT token from user-service first (all endpoints require auth)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

# Test registration service
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8082/api/registrations/my-registrations
```

> [!IMPORTANT]
> All registration endpoints require JWT authentication from user-service


## API Endpoints

### All Endpoints Require JWT Token

#### 1. Get My Registrations
```bash
GET /api/registrations/my-registrations
Authorization: Bearer <JWT_TOKEN>
```

**Response:**
```json
[
  {
    "id": 1,
    "event": {
      "id": 1,
      "name": "Spring Boot Workshop",
      "eventDate": "2025-12-25T10:00:00",
      "location": "Virtual"
    },
    "userId": 1,
    "username": "testuser",
    "registeredAt": "2025-12-10T15:30:00",
    "status": "CONFIRMED"
  }
]
```

#### 2. Register for Event
```bash
POST /api/registrations/events/{eventId}
Authorization: Bearer <JWT_TOKEN>
```

**Response:**
```json
{
  "id": 1,
  "eventId": 1,
  "userId": 1,
  "username": "testuser",
  "registeredAt": "2025-12-10T15:30:00",
  "status": "CONFIRMED"
}
```

**Business Rules:**
- Event must exist and be active
- Event must have available capacity
- User cannot register twice for same event
- Event capacity is automatically incremented

#### 3. Get Event Registrations
```bash
GET /api/registrations/events/{eventId}
Authorization: Bearer <JWT_TOKEN>
```

Returns all registrations for a specific event.

**Response:**
```json
[
  {
    "id": 1,
    "userId": 1,
    "username": "testuser",
    "email": "test@example.com",
    "registeredAt": "2025-12-10T15:30:00",
    "status": "CONFIRMED"
  },
  {
    "id": 2,
    "userId": 2,
    "username": "johndoe",
    "email": "john@example.com",
    "registeredAt": "2025-12-10T16:00:00",
    "status": "CONFIRMED"
  }
]
```

#### 4. Cancel Registration
```bash
DELETE /api/registrations/{registrationId}
Authorization: Bearer <JWT_TOKEN>
```

**Response:**
```json
{
  "message": "Registration cancelled successfully",
  "registrationId": 1
}
```

**Business Rules:**
- User can only cancel their own registrations
- Event capacity is automatically decremented
- Registration is removed from database

## Testing

### Complete Registration Flow

```bash
# 1. Get JWT token (using admin credentials)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

# 2. Create an event (on event-service)
EVENT_RESPONSE=$(curl -s -X POST http://localhost:8081/api/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Workshop",
    "description": "Learning session",
    "eventDate": "2025-12-25T14:00:00",
    "location": "Virtual",
    "maxCapacity": 50,
    "registrationFee": 0
  }')

EVENT_ID=$(echo $EVENT_RESPONSE | grep -o '"id":[0-9]*' | cut -d':' -f2)

# 3. Register for the event
curl -X POST http://localhost:8082/api/registrations/events/$EVENT_ID \
  -H "Authorization: Bearer $TOKEN"

# 4. View my registrations
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8082/api/registrations/my-registrations

# 5. View event participants
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8082/api/registrations/events/$EVENT_ID
```

### Using Postman

Import `Registration-Service.postman_collection.json` from the project root.

## Database Schema

```sql
CREATE TABLE event_registrations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  username VARCHAR(50),
  email VARCHAR(100),
  registered_at TIMESTAMP,
  status VARCHAR(20) DEFAULT 'CONFIRMED',
  UNIQUE (event_id, user_id)
);
```

### Indexes
- `UNIQUE (event_id, user_id)` - Prevents duplicate registrations
- Index on `user_id` for fast user history queries
- Index on `event_id` for fast participant queries

## Business Logic

### Registration Validation

```java
1. Check if event exists and is active
2. Check if event has available capacity
3. Check if user is not already registered
4. Create registration
5. Increment event's currentRegistrations count
```

### Cancellation Logic

```java
1. Check if registration exists
2. Check if user owns the registration
3. Delete registration
4. Decrement event's currentRegistrations count
```

## Error Handling

| Error | Status Code | Message |
|-------|-------------|---------|
| Event not found | 404 | "Event not found" |
| Event full | 400 | "Event has reached maximum capacity" |
| Already registered | 400 | "User already registered for this event" |
| Not authorized | 403 | "User not authorized to cancel this registration" |
| No JWT token | 401 | "Full authentication is required" |

## Integration with Other Services

### Event Service
- Fetches event details for validation
- Updates event capacity (via HTTP calls or shared database)

### User Service
- Validates JWT tokens
- Extracts user information from token

## Dependencies

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

## Configuration

### JWT Validation

```properties
# Must match user-service
jwt.secret=ThisIsAVeryStrongSecretKeyForJwtTokenGeneration2025
jwt.expiration=86400000
```

### Event Service URL

```properties
# For fetching event details
event.service.url=http://localhost:8081
```

## Troubleshooting

### 401 Unauthorized

**Problem:** All requests return 401
**Solution:** Ensure JWT token is included in Authorization header

```bash
# Correct
curl -H "Authorization: Bearer $TOKEN" ...

# Wrong
curl ...
```

### Event Not Found (when event exists)

**Problem:** Registration fails with "Event not found"
**Solution:** Ensure event-service is running on port 8081

```bash
# Check event service
curl http://localhost:8081/api/events/1
```

### Duplicate Registration Error

**Problem:** Cannot register for event
**Solution:** Check if you're already registered

```bash
# View your registrations
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8082/api/registrations/my-registrations
```

### Port Already in Use

```bash
lsof -ti:8082 | xargs kill -9
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8082"
```

## Future Enhancements

- [ ] Waitlist support when event is full
- [ ] Email notifications on registration
- [ ] Payment processing integration
- [ ] QR code generation for tickets
- [ ] Registration cancellation deadlines

## Related Services

- [User Service](../user-service/README.md) - Provides JWT authentication
- [Event Service](../event-service/README.md) - Manages events

## Back to Main Documentation

[← Back to Main README](../README.md)
