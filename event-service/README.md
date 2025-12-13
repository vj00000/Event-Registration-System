# Event Service

Event management microservice with public browsing and protected creation/management.

**Port:** 8081  
**Base URL:** `http://localhost:8081`

## Overview

Event Service handles all event-related operations including creation, updates, deletion, and queries. It features a hybrid security model with public GET endpoints and JWT-protected POST/PUT/DELETE operations.

## Features

- ✅ Browse events publicly (no authentication)
- ✅ Create events (JWT required)
- ✅ Update/Delete events (Admin only)
- ✅ Search and filter events
- ✅ Capacity management
- ✅ Soft delete support
- ✅ User-specific event queries

## Security Model

| Method | Authentication | Role Requirement |
|--------|---------------|------------------|
| GET | ❌ Public | None |
| POST | ✅ JWT Required | USER or ADMIN |
| PUT | ✅ JWT Required | ADMIN only |
| DELETE | ✅ JWT Required | ADMIN only |

## Architecture

```
┌─────────────────────────────────────────┐
│         Event Service (8081)            │
├─────────────────────────────────────────┤
│  Controllers                            │
│  ├── EventController                    │
│  Security                               │
│  ├── JwtUtil (validates tokens)         │
│  ├── JwtAuthenticationFilter            │
│  └── SecurityConfig                     │
│  Services                               │
│  └── EventService                       │
│  Repositories                           │
│  └── EventRepository                    │
└─────────────────────────────────────────┘
```

## Quick Start

### Run the Service

```bash
cd event-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Verify It's Running

```bash
curl http://localhost:8081/api/events
# Response: [] or list of events
```

> [!NOTE]
> GET endpoints are public, but creating events requires JWT authentication from user-service (port 8080)


## API Endpoints

### Public Endpoints (No Authentication)

#### 1. Get All Events
```bash
GET /api/events
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "Spring Boot Workshop",
    "description": "Learn Spring Boot fundamentals",
    "eventDate": "2025-12-25T10:00:00",
    "location": "Virtual",
    "maxCapacity": 100,
    "currentRegistrations": 15,
    "registrationFee": 0,
    "createdById": 1,
    "isActive": true
  }
]
```

#### 2. Get Event by ID
```bash
GET /api/events/{id}
```

#### 3. Get Upcoming Events
```bash
GET /api/events/upcoming
```

Returns all future events that are active.

#### 4. Get Available Events
```bash
GET /api/events/available
```

Returns events with remaining capacity (currentRegistrations < maxCapacity).

#### 5. Search Events
```bash
GET /api/events/search?q=workshop
```

Search by name, description, or location.

---

### Protected Endpoints (JWT Required)

#### 6. Create Event
```bash
POST /api/events
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Spring Boot Workshop",
  "description": "Learn Spring Boot fundamentals and build microservices",
  "eventDate": "2025-12-25T10:00:00",
  "location": "Virtual",
  "maxCapacity": 100,
  "registrationFee": 0
}
```

**Response:**
```json
{
  "id": 1,
  "name": "Spring Boot Workshop",
  "description": "Learn Spring Boot fundamentals and build microservices",
  "eventDate": "2025-12-25T10:00:00",
  "location": "Virtual",
  "maxCapacity": 100,
  "currentRegistrations": 0,
  "registrationFee": 0,
  "createdById": 1,
  "createdAt": "2025-12-10T21:55:59.852244",
  "updatedAt": "2025-12-10T21:55:59.852248",
  "isActive": true
}
```

#### 7. Update Event (Admin Only)
```bash
PUT /api/events/{id}
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

**Request Body:** Same as Create Event

#### 8. Delete Event (Admin Only)
```bash
DELETE /api/events/{id}
Authorization: Bearer <JWT_TOKEN>
```

Performs soft delete (sets `isActive` to false).

#### 9. Get My Events
```bash
GET /api/events/my-events
Authorization: Bearer <JWT_TOKEN>
```

Returns all events created by the authenticated user.

## Testing

### Public Access (No Token)

```bash
# Browse all events
curl http://localhost:8081/api/events

# Get upcoming events
curl http://localhost:8081/api/events/upcoming

# Search for events
curl "http://localhost:8081/api/events/search?q=workshop"
```

### Authenticated Access (With Token)

```bash
# 1. Get JWT token from user-service (use admin credentials)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

# 2. Create an event
curl -X POST http://localhost:8081/api/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Workshop",
    "description": "Learning session",
    "eventDate": "2025-12-25T14:00:00",
    "location": "Virtual",
    "maxCapacity": 50,
    "registrationFee": 10.00
  }'

# 3. Get my created events
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8081/api/events/my-events
```


### Using Postman

Import `Event-Service.postman_collection.json` from the project root.

## Database Schema

```sql
CREATE TABLE events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  event_date TIMESTAMP NOT NULL,
  location VARCHAR(255),
  max_capacity INTEGER,
  current_registrations INTEGER DEFAULT 0,
  registration_fee DECIMAL(10,2) DEFAULT 0,
  created_by_id BIGINT NOT NULL,
  created_at TIMESTAMP,
  updated_at TIMESTAMP,
  is_active BOOLEAN DEFAULT TRUE
);
```

## JWT Validation

Event Service validates JWT tokens issued by User Service:

```java
// Shared JWT Secret (must match user-service)
jwt.secret=ThisIsAVeryStrongSecretKeyForJwtTokenGeneration2025
```

The service extracts:
- Username
- User ID
- Roles (for authorization)

## Security Configuration

### Public Endpoints
```java
.requestMatchers(HttpMethod.GET, "/api/events/**").permitAll()
```

### Protected Endpoints
```java
.anyRequest().authenticated()
```

## Business Rules

1. **Event Date:** Must be in the future
2. **Max Capacity:** Must be positive number
3. **Registration Fee:** Can be 0 or positive
4. **Soft Delete:** Events are marked inactive, not removed
5. **Creator Tracking:** Events track who created them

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

## Troubleshooting

### 403 Forbidden on POST/PUT/DELETE

**Problem:** Creating/updating events returns 403
**Solution:** Ensure you include JWT token in Authorization header

```bash
# Correct
curl -H "Authorization: Bearer $TOKEN" -X POST ...

# Wrong (missing token)
curl -X POST ...
```

### Token Invalid

**Problem:** Valid token rejected
**Solution:** Ensure JWT secret matches user-service

```properties
# Must be same in both services
jwt.secret=ThisIsAVeryStrongSecretKeyForJwtTokenGeneration2025
```

### Port Already in Use

```bash
lsof -ti:8081 | xargs kill -9
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

## Related Services

- [User Service](../user-service/README.md) - Generates JWT tokens
- [Registration Service](../registration-service/README.md) - Handles event registrations

## Back to Main Documentation

[← Back to Main README](../README.md)
