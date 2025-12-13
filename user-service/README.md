# User Service

Authentication and user management microservice with JWT token generation.

**Port:** 8080  
**Base URL:** `http://localhost:8080`

## Overview

User Service is the authentication gateway for the Event Registration System. It handles user registration, login, JWT token generation, and user management operations.

## Features

- ✅ User registration with email validation
- ✅ Login with JWT token generation
- ✅ Role-based access control (USER, ADMIN)
- ✅ **Auto-created admin user on first startup**
- ✅ User management (Admin only)
- ✅ Username/Email availability checking
- ✅ BCrypt password encryption
- ✅ 24-hour JWT token expiration


## Architecture

```
┌─────────────────────────────────────────┐
│          User Service (8080)            │
├─────────────────────────────────────────┤
│  Controllers                            │
│  ├── AuthController                     │
│  Configuration                          │
│  ├── SecurityConfig                     │
│  └── DataLoader (creates admin user)    │
│  Security                               │
│  ├── JwtUtil                            │
│  └── JwtAuthenticationFilter            │
│  Services                               │
│  ├── AuthService                        │
│  └── UserService                        │
│  Repositories                           │
│  ├── UserRepository                     │
│  └── AuthorityRepository                │
└─────────────────────────────────────────┘
```


## Quick Start

### Run the Service

```bash
cd user-service
mvn spring-boot:run
```

The service will start on **port 8080** and automatically create a default admin user if none exists.

> [!NOTE]
> On first startup, the service creates an admin user with credentials: `admin` / `admin123`

### Verify It's Running

```bash
curl http://localhost:8080/api/auth/check-username?username=test
# Response: true or false
```

### Login as Admin

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```


## API Endpoints

### Public Endpoints (No Authentication)

#### 1. User Registration
```bash
POST /api/auth/register
```

**Request Body:**
```json
{
  "username": "johndoe",
  "password": "SecurePass123",
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "expirationTime": 86400000,
  "id": 1,
  "username": "johndoe",
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "roles": ["ROLE_USER"]
}
```

#### 2. User Login
```bash
POST /api/auth/login
```

**Request Body:**
```json
{
  "username": "johndoe",
  "password": "SecurePass123"
}
```

**Response:** Same as registration (includes JWT token)

#### 3. Check Username Availability
```bash
GET /api/auth/check-username?username=johndoe
```

**Response:** `true` (exists) or `false` (available)

#### 4. Check Email Availability
```bash
GET /api/auth/check-email?email=john@example.com
```

**Response:** `true` (exists) or `false` (available)

---

### Protected Endpoints (Admin Only)

All admin endpoints require JWT token with `ROLE_ADMIN`.

#### 5. Get All Users
```bash
GET /api/auth/users
Authorization: Bearer <JWT_TOKEN>
```

**Response:**
```json
[
  {
    "id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "firstName": "Admin",
    "lastName": "User",
    "roles": ["ROLE_USER", "ROLE_ADMIN"]
  }
]
```

#### 6. Get User by ID
```bash
GET /api/auth/users/{userId}
Authorization: Bearer <JWT_TOKEN>
```

#### 7. Promote User to Admin
```bash
PUT /api/auth/users/{userId}/promote
Authorization: Bearer <JWT_TOKEN>
```

#### 8. Demote User from Admin
```bash
PUT /api/auth/users/{userId}/demote
Authorization: Bearer <JWT_TOKEN>
```

## Security Configuration

### JWT Token

- **Algorithm:** HS256
- **Secret Key:** `ThisIsAVeryStrongSecretKeyForJwtTokenGeneration2025`
- **Expiration:** 24 hours (86400000 ms)
- **Token Structure:**
  ```json
  {
    "sub": "username",
    "userId": 1,
    "email": "user@example.com",
    "roles": ["ROLE_USER"],
    "iat": 1702483200,
    "exp": 1702569600
  }
  ```

### Password Security

- Passwords are encrypted using **BCrypt**
- Minimum password length: 8 characters (recommended)
- Passwords are never returned in API responses

## Testing

### Using cURL

```bash
# 1. Login with admin user
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

echo "Logged in as admin, token: ${TOKEN:0:50}..."

# 2. Register a new user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "password": "SecurePass123",
    "email": "newuser@example.com",
    "firstName": "New",
    "lastName": "User"
  }'

# 3. Get all users (admin only)
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/auth/users

# 4. Promote user to admin (admin only)
curl -X PUT -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/auth/users/2/promote
```


### Using Postman

Import `User-Service.postman_collection.json` from the project root.

The collection includes:
- ✅ Auto token storage after login
- ✅ Pre-configured requests
- ✅ Test scripts for validation

## Database Schema

### Users Table
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  email VARCHAR(100) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(50),
  last_name VARCHAR(50),
  enabled BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);
```

### Authorities Table
```sql
CREATE TABLE authorities (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  authority VARCHAR(50) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

## Pre-loaded Test Data

The system automatically creates a default admin user on first startup:

> [!WARNING]
> **Default Admin Credentials - Change in Production!**

```json
{
  "username": "admin",
  "password": "admin123",
  "email": "admin@eventregistration.com",
  "firstName": "Admin",
  "lastName": "User",
  "roles": ["ROLE_USER", "ROLE_ADMIN"]
}
```

**Security Notes:**
- This admin user is created automatically if no admin exists
- The password is BCrypt encrypted in the database
- **Change the default password immediately in production environments**
- For production, consider using environment variables for admin credentials

**Login as Admin:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```


## Configuration

### application.yml (if needed)

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:mem:userdb
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true

jwt:
  secret: ThisIsAVeryStrongSecretKeyForJwtTokenGeneration2025
  expiration: 86400000
```

## Dependencies

```xml
<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <!-- Spring Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <!-- JWT -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.11.5</version>
    </dependency>
    
    <!-- H2 Database -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

## Troubleshooting

### Port Already in Use

```bash
# Find process on port 8080
lsof -ti:8080

# Kill the process
lsof -ti:8080 | xargs kill -9

# Or run on different port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=9090"
```

### JWT Token Issues

- **Token Expired:** Tokens expire after 24 hours - login again
- **Invalid Token:** Ensure the secret key matches across all services
- **Missing Authorization Header:** Include `Authorization: Bearer <token>`

## Related Services

- [Event Service](../event-service/README.md) - Uses JWT tokens from this service
- [Registration Service](../registration-service/README.md) - Uses JWT tokens from this service

## Back to Main Documentation

[← Back to Main README](../README.md)
