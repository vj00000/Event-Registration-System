# Event Registration System

![CI Status](https://github.com/vj00000/Event-Registration-System/actions/workflows/ci.yml/badge.svg)

A **Spring Boot microservices** architecture for managing events and registrations with JWT authentication and role-based authorization.


## 🏗️ Architecture

```
┌─────────────────┐      ┌─────────────────┐      ┌──────────────────────┐
│  User Service   │      │  Event Service  │      │ Registration Service │
│    Port 8080    │      │    Port 8081    │      │      Port 8082       │
└─────────────────┘      └─────────────────┘      └──────────────────────┘
```

### Services

| Service | Port | Description | Documentation |
|---------|------|-------------|---------------|
| **user-service** | 8080 | Authentication, user management, JWT token generation | [README](user-service/README.md) |
| **event-service** | 8081 | Event creation, management, and queries | [README](event-service/README.md) |
| **registration-service** | 8082 | Event registrations and capacity management | [README](registration-service/README.md) |

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Run All Services

```bash
# Terminal 1 - User Service
cd user-service
mvn spring-boot:run

# Terminal 2 - Event Service
cd event-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# Terminal 3 - Registration Service
cd registration-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8082"
```

Or use the automated test script:
```bash
bash test_all_services.sh
```

> [!NOTE]
> On first startup, the user-service automatically creates an admin user (admin/admin123) for immediate use.


### Verify Services Are Running

```bash
# User Service
curl http://localhost:8080/api/auth/check-username?username=test

# Event Service
curl http://localhost:8081/api/events

# Registration Service (requires JWT)
curl http://localhost:8082/api/registrations/my-registrations
```

## 🔐 Authentication Flow

```mermaid
sequenceDiagram
    participant Client
    participant UserService
    participant EventService
    participant RegService
    
    Client->>UserService: POST /api/auth/login
    UserService-->>Client: JWT Token
    
    Client->>EventService: POST /api/events + JWT
    EventService->>EventService: Validate JWT
    EventService-->>Client: Event Created
    
    Client->>RegService: POST /api/registrations/events/1 + JWT
    RegService->>RegService: Validate JWT
    RegService-->>Client: Registration Success
```

## 📝 Quick Test

```bash
# 1. Login to get JWT token (using auto-created admin user)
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
    "maxCapacity": 100,
    "registrationFee": 0
  }'

# 3. Register for the event
curl -X POST http://localhost:8082/api/registrations/events/1 \
  -H "Authorization: Bearer $TOKEN"
```

## 🧪 Testing

### Postman Collections

Import these collections into Postman:
- `User-Service.postman_collection.json` - User authentication and management
- `Event-Service.postman_collection.json` - Event operations
- `Registration-Service.postman_collection.json` - Registration operations
- `Event-Registration-System.postman_environment.json` - Environment variables

See [POSTMAN_README.md](POSTMAN_README.md) for detailed testing instructions.

### Automated Testing

```bash
# Run comprehensive test suite
bash test_all_services.sh
```

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.1.5**
  - Spring Web
  - Spring Security
  - Spring Data JPA
- **JWT (JJWT 0.11.5)** - Token-based authentication
- **H2 Database** - In-memory database
- **PostgreSQL** - Production database support
- **Maven** - Build automation

## 📚 Documentation

- **Main README** - This file (overview)
- **Service READMEs** - Detailed service-specific documentation
  - [user-service/README.md](user-service/README.md)
  - [event-service/README.md](event-service/README.md)
  - [registration-service/README.md](registration-service/README.md)
- **Postman Guide** - [POSTMAN_README.md](POSTMAN_README.md)
- **Implementation Details** - [walkthrough.md](.gemini/antigravity/brain/9b669e70-f051-4976-887a-a336d285c28e/walkthrough.md)

## � Security

All services use JWT token authentication:
- **user-service** generates JWT tokens
- **event-service** and **registration-service** validate tokens
- All services share the same JWT secret key for validation
- Tokens expire after 24 hours

## � API Overview

### User Service (Port 8080)
- Authentication (login, register)
- User management (admin operations)
- JWT token generation

### Event Service (Port 8081)
- **Public:** GET endpoints (browse events)
- **Protected:** POST, PUT, DELETE (requires JWT)

### Registration Service (Port 8082)
- **All endpoints require JWT**
- Register/cancel registrations
- View registration history

## � Service Health Check

```bash
# Check all services
lsof -ti:8080 && echo "✓ User Service running"
lsof -ti:8081 && echo "✓ Event Service running"
lsof -ti:8082 && echo "✓ Registration Service running"
```

## 🔑 Default Admin User

> [!WARNING]
> **Change Default Password in Production!**

The system automatically creates a default admin user on first startup:

```json
{
  "username": "admin",
  "password": "admin123",
  "email": "admin@eventregistration.com",
  "roles": ["ROLE_USER", "ROLE_ADMIN"]
}
```

Use these credentials to login and create/manage other users. Change the password immediately in production environments.


## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## � License

This project is licensed under the MIT License.
