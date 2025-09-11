# Event Registration System - API Documentation

## Overview

This document provides detailed information about the Event Registration System API endpoints, request/response formats, and authentication mechanisms.

## Base URL

```
http://localhost:8080/api
```

## Authentication

The API uses JWT (JSON Web Token) based authentication. Include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## Response Format

All API responses follow a consistent format:

### Success Response
```json
{
  "data": { ... },
  "message": "Success message"
}
```

### Error Response
```json
{
  "error": "Error message",
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400
}
```

## Endpoints

### 1. Authentication Endpoints

#### 1.1 User Registration

**Endpoint**: `POST /auth/register`

**Description**: Register a new user account

**Request Body**:
```json
{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Validation Rules**:
- `username`: 3-50 characters, unique
- `email`: Valid email format, unique
- `password`: Minimum 6 characters
- `firstName`: Required, not blank
- `lastName`: Required, not blank

**Success Response** (200):
```json
{
  "message": "User registered successfully!",
  "user": {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe"
  }
}
```

**Error Responses**:
- `400`: Validation errors or username/email already exists

#### 1.2 User Login

**Endpoint**: `POST /auth/login`

**Description**: Authenticate user and receive JWT token

**Request Body**:
```json
{
  "usernameOrEmail": "john_doe",
  "password": "password123"
}
```

**Success Response** (200):
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "roles": ["ROLE_USER"]
}
```

**Error Response**:
- `400`: Invalid credentials

#### 1.3 Check Username Availability

**Endpoint**: `GET /auth/check-username?username={username}`

**Description**: Check if username is available

**Success Response** (200):
```json
{
  "available": true,
  "message": "Username is available"
}
```

#### 1.4 Check Email Availability

**Endpoint**: `GET /auth/check-email?email={email}`

**Description**: Check if email is available

**Success Response** (200):
```json
{
  "available": false,
  "message": "Email is already in use"
}
```

### 2. Event Endpoints

#### 2.1 Get All Events

**Endpoint**: `GET /events`

**Description**: Retrieve all active events

**Query Parameters**:
- None

**Success Response** (200):
```json
[
  {
    "id": 1,
    "name": "Spring Boot Workshop",
    "description": "Learn Spring Boot development",
    "eventDate": "2024-12-15T10:00:00",
    "location": "Tech Center, Room 101",
    "maxCapacity": 50,
    "currentRegistrations": 25,
    "registrationFee": 25.00,
    "createdById": 1,
    "createdByUsername": "admin",
    "createdAt": "2024-01-15T08:00:00",
    "updatedAt": "2024-01-15T08:00:00",
    "isActive": true
  }
]
```

#### 2.2 Get Events with Pagination

**Endpoint**: `GET /events/paginated`

**Description**: Retrieve events with pagination and sorting

**Query Parameters**:
- `page`: Page number (default: 0)
- `size`: Page size (default: 10)
- `sortBy`: Sort field (default: eventDate)
- `sortDir`: Sort direction (asc/desc, default: asc)

**Example**: `GET /events/paginated?page=0&size=5&sortBy=name&sortDir=desc`

**Success Response** (200):
```json
{
  "content": [...],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 5
  },
  "totalElements": 25,
  "totalPages": 5,
  "first": true,
  "last": false
}
```

#### 2.3 Get Event by ID

**Endpoint**: `GET /events/{id}`

**Description**: Retrieve a specific event by ID

**Path Parameters**:
- `id`: Event ID

**Success Response** (200):
```json
{
  "id": 1,
  "name": "Spring Boot Workshop",
  "description": "Learn Spring Boot development",
  "eventDate": "2024-12-15T10:00:00",
  "location": "Tech Center, Room 101",
  "maxCapacity": 50,
  "currentRegistrations": 25,
  "registrationFee": 25.00,
  "createdById": 1,
  "createdByUsername": "admin",
  "createdAt": "2024-01-15T08:00:00",
  "updatedAt": "2024-01-15T08:00:00",
  "isActive": true
}
```

**Error Response**:
- `404`: Event not found

#### 2.4 Create Event

**Endpoint**: `POST /events`

**Description**: Create a new event

**Authentication**: Required (USER or ADMIN role)

**Request Body**:
```json
{
  "name": "Spring Boot Workshop",
  "description": "Learn Spring Boot development",
  "eventDate": "2024-12-15T10:00:00",
  "location": "Tech Center, Room 101",
  "maxCapacity": 50,
  "registrationFee": 25.00
}
```

**Validation Rules**:
- `name`: Required, max 200 characters
- `eventDate`: Required, future date
- `location`: Required, max 255 characters
- `maxCapacity`: Required, positive number
- `registrationFee`: Optional, non-negative

**Success Response** (200):
```json
{
  "id": 1,
  "name": "Spring Boot Workshop",
  "description": "Learn Spring Boot development",
  "eventDate": "2024-12-15T10:00:00",
  "location": "Tech Center, Room 101",
  "maxCapacity": 50,
  "currentRegistrations": 0,
  "registrationFee": 25.00,
  "createdById": 1,
  "createdByUsername": "john_doe",
  "createdAt": "2024-01-15T08:00:00",
  "updatedAt": "2024-01-15T08:00:00",
  "isActive": true
}
```

#### 2.5 Update Event

**Endpoint**: `PUT /events/{id}`

**Description**: Update an existing event

**Authentication**: Required (Event owner or ADMIN role)

**Path Parameters**:
- `id`: Event ID

**Request Body**: Same as Create Event

**Success Response** (200): Updated event object

**Error Responses**:
- `400`: Validation errors or permission denied
- `404`: Event not found

#### 2.6 Delete Event

**Endpoint**: `DELETE /events/{id}`

**Description**: Soft delete an event (sets isActive to false)

**Authentication**: Required (Event owner or ADMIN role)

**Path Parameters**:
- `id`: Event ID

**Success Response** (200):
```json
{
  "message": "Event deleted successfully"
}
```

#### 2.7 Get My Events

**Endpoint**: `GET /events/my-events`

**Description**: Get events created by the current user

**Authentication**: Required

**Success Response** (200): Array of event objects

#### 2.8 Search Events

**Endpoint**: `GET /events/search?q={searchTerm}`

**Description**: Search events by name, description, or location

**Query Parameters**:
- `q`: Search term

**Success Response** (200): Array of matching event objects

#### 2.9 Get Upcoming Events

**Endpoint**: `GET /events/upcoming`

**Description**: Get all upcoming active events

**Success Response** (200): Array of upcoming event objects

#### 2.10 Get Events with Available Capacity

**Endpoint**: `GET /events/available`

**Description**: Get events that still have available registration slots

**Success Response** (200): Array of available event objects

### 3. Registration Endpoints

#### 3.1 Register for Event

**Endpoint**: `POST /registrations/events/{eventId}`

**Description**: Register the current user for an event

**Authentication**: Required

**Path Parameters**:
- `eventId`: Event ID

**Query Parameters**:
- `notes`: Optional registration notes

**Success Response** (200):
```json
{
  "message": "Successfully registered for the event",
  "registration": {
    "id": 1,
    "eventId": 1,
    "eventName": "Spring Boot Workshop",
    "registrationDate": "2024-01-15T10:00:00",
    "status": "CONFIRMED"
  }
}
```

**Error Responses**:
- `400`: Already registered, event full, or event not available

#### 3.2 Cancel Registration

**Endpoint**: `DELETE /registrations/events/{eventId}`

**Description**: Cancel user's registration for an event

**Authentication**: Required

**Path Parameters**:
- `eventId`: Event ID

**Success Response** (200):
```json
{
  "message": "Registration cancelled successfully"
}
```

#### 3.3 Get My Registrations

**Endpoint**: `GET /registrations/my-registrations`

**Description**: Get all registrations for the current user

**Authentication**: Required

**Success Response** (200):
```json
[
  {
    "id": 1,
    "event": {
      "id": 1,
      "name": "Spring Boot Workshop",
      "eventDate": "2024-12-15T10:00:00",
      "location": "Tech Center, Room 101"
    },
    "registrationDate": "2024-01-15T10:00:00",
    "status": "CONFIRMED",
    "paymentStatus": "PENDING",
    "notes": "Looking forward to this event!"
  }
]
```

#### 3.4 Get My Upcoming Registrations

**Endpoint**: `GET /registrations/my-registrations/upcoming`

**Description**: Get upcoming registrations for the current user

**Authentication**: Required

**Success Response** (200): Array of upcoming registration objects

#### 3.5 Check Registration Status

**Endpoint**: `GET /registrations/events/{eventId}/check`

**Description**: Check if current user is registered for an event

**Authentication**: Required

**Path Parameters**:
- `eventId`: Event ID

**Success Response** (200):
```json
{
  "registered": true
}
```

### 4. Admin Endpoints

#### 4.1 Get Event Registrations

**Endpoint**: `GET /registrations/events/{eventId}`

**Description**: Get all registrations for a specific event

**Authentication**: Required (ADMIN role)

**Path Parameters**:
- `eventId`: Event ID

**Success Response** (200): Array of registration objects with user details

#### 4.2 Get Confirmed Event Registrations

**Endpoint**: `GET /registrations/events/{eventId}/confirmed`

**Description**: Get confirmed registrations for a specific event

**Authentication**: Required (ADMIN role)

**Success Response** (200): Array of confirmed registration objects

#### 4.3 Update Registration Status

**Endpoint**: `PATCH /registrations/{registrationId}/status`

**Description**: Update registration status

**Authentication**: Required (ADMIN role)

**Path Parameters**:
- `registrationId`: Registration ID

**Query Parameters**:
- `status`: New status (CONFIRMED, CANCELLED, WAITLISTED)

**Success Response** (200):
```json
{
  "message": "Registration status updated successfully",
  "registration": {
    "id": 1,
    "status": "CONFIRMED",
    "eventName": "Spring Boot Workshop",
    "userName": "john_doe"
  }
}
```

## Error Codes

| HTTP Code | Description |
|-----------|-------------|
| 200 | Success |
| 400 | Bad Request (validation errors, business logic errors) |
| 401 | Unauthorized (invalid or missing token) |
| 403 | Forbidden (insufficient permissions) |
| 404 | Not Found (resource doesn't exist) |
| 500 | Internal Server Error |

## Rate Limiting

Currently, no rate limiting is implemented. In production, consider implementing rate limiting based on your requirements.

## Versioning

The current API version is v1. Future versions will be indicated in the URL path (e.g., `/api/v2/events`).

## SDK and Client Libraries

Currently, no official SDKs are available. You can use any HTTP client library in your preferred programming language to interact with the API.

## Postman Collection

A Postman collection with example requests is available in the repository under `/docs/postman/`.
