# 🎪 Event Registration System

A comprehensive **Spring Boot** application for managing events and registrations with full CRUD operations, **JWT authentication**, and **role-based authorization**, built with modern Java technologies.

## 🚀 Features

### ✨ **Core Functionality**
- **Event Management**: Create, update, delete, and view events
- **User Registration**: Register users for events with capacity management
- **JWT Authentication**: Secure token-based authentication system
- **Role-based Authorization**: Admin and User roles with method-level security
- **User Management**: Admin-only user listing with secure data filtering
- **Soft Deletes**: Events are marked inactive instead of hard deletion
- **Pagination Support**: Efficient handling of large datasets
- **Data Validation**: Comprehensive input validation and business rules

### 🛠️ **Technical Features**
- **RESTful API**: 15+ endpoints across 3 controllers
- **JWT Security**: Token generation, validation, and role-based access control
- **Spring Security**: Complete authentication and authorization framework
- **Database Integration**: H2 in-memory database for development
- **JSON Optimization**: Fixed circular references with `@JsonIdentityInfo`
- **Sample Data**: Automatic data loading via `CommandLineRunner`
- **Clean Architecture**: Layered design (Controllers → Services → Repositories)
- **Password Security**: BCrypt encryption for user passwords

## 📋 **API Endpoints**

### 🔐 Auth Controller (`/api/auth`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/login` | User login, returns JWT token | ❌ No |
| POST | `/register` | User registration, returns JWT token | ❌ No |
| GET | `/users` | Get all users (Admin only) | ✅ JWT + ADMIN |
| GET | `/users/{userId}` | Get user by ID (Admin only) | ✅ JWT + ADMIN |
| PUT | `/users/{userId}/promote` | Promote user to admin role | ✅ JWT + ADMIN |
| PUT | `/users/{userId}/demote` | Remove admin role from user | ✅ JWT + ADMIN |
| GET | `/check-username?username={username}` | Check if username exists | ❌ No |
| GET | `/check-email?email={email}` | Check if email exists | ❌ No |

### 🎪 Event Controller (`/api/events`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/` | Get all active events | ✅ JWT Token |
| GET | `/?page=0&size=5&sort=name` | Get events with pagination | ✅ JWT Token |
| GET | `/{eventId}` | Get specific event by ID | ✅ JWT Token |
| POST | `/` | Create new event | ✅ JWT Token (USER/ADMIN) |
| PUT | `/{eventId}` | Update existing event | ✅ JWT Token (ADMIN only) |
| DELETE | `/{eventId}` | Soft delete event | ✅ JWT Token (ADMIN only) |
| GET | `/my-events` | Get events created by current user | ✅ JWT Token |

### 📝 Event Registration Controller (`/api/registrations`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/events/{eventId}` | Register for event | ✅ JWT Token |
| GET | `/my-registrations` | Get current user's registrations | ✅ JWT Token |
| GET | `/events/{eventId}` | Get all registrations for event | ✅ JWT Token |
| DELETE | `/{registrationId}` | Cancel registration | ✅ JWT Token |

## 🏗️ **Technology Stack**

- **Java 17**
- **Spring Boot 3.1.5**
- **Spring Web** - RESTful API development
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence layer
- **JWT (JJWT)** - JSON Web Token implementation
- **H2 Database** - In-memory database for development
- **PostgreSQL** - Production database support
- **Maven** - Dependency management and build automation
- **Jackson** - JSON serialization/deserialization
- **Hibernate** - ORM framework
- **Bean Validation** - Input validation
- **BCrypt** - Password hashing and security

## 🚀 **Getting Started**

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Installation & Running

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/event-registration-system.git
   cd event-registration-system
   ```

2. **Run the application**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev" -DskipTests=true
   ```

3. **Verify it's running**
   ```bash
   curl http://localhost:8080/api/events
   # Should return: {"error": "Full authentication is required"}
   ```

4. **Test Authentication**
   ```bash
   # Login as admin
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username": "admin", "password": "admin123"}'
   ```

The application will start on `http://localhost:8080`

### 👥 **Pre-loaded Users**
| Username | Password | Roles | Access Level |
|----------|----------|-------|--------------|
| `admin` | `admin123` | ADMIN, USER | Full access |
| `john_doe` | `password123` | USER | Limited access |

## 🧪 **Testing with Postman**

### Import Collection
1. Import `Event-Registration-System.postman_collection.json`
2. Import `Event-Registration-System.postman_environment.json`
3. Select "Event Registration System - Local" environment
4. Follow the testing guide in `POSTMAN_API_GUIDE.md`

### Authentication Workflow
1. **Login first** to get JWT token (automatically stored in Postman)
2. **Use any protected endpoint** (token included automatically)
3. **Test different roles** (admin vs user access)

### Sample API Calls
```bash
# 1. Login to get JWT token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'

# 2. Use the token for authenticated requests
TOKEN="your_jwt_token_here"

# Get all events (requires authentication)
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/events

# Create new event (requires authentication)
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Workshop",
    "description": "Learning session",
    "eventDate": "2025-12-25T14:00:00",
    "location": "Room A",
    "maxCapacity": 30,
    "registrationFee": 50.00
  }'

# Register for event (requires authentication)
curl -X POST http://localhost:8080/api/registrations/events/1 \
  -H "Authorization: Bearer $TOKEN"
```

## 📊 **Database Schema**

### Tables
- **`users`** - User information and credentials
- **`authorities`** - User roles (ROLE_USER, ROLE_ADMIN)
- **`events`** - Event details and metadata
- **`event_registrations`** - User registrations for events

### Sample Data
The application automatically loads sample data including:
- **Users**: admin (ADMIN+USER), john_doe (USER) with encrypted passwords
- **Events**: Spring Boot Workshop, Java Conference, React Meetup
- **Registrations**: Pre-existing registrations for testing
- **Authorities**: Role-based permissions for each user

## 🔧 **Configuration**

### Profiles
- **`dev`**: Uses H2 in-memory database
- **`default`**: Configured for PostgreSQL (for production)

### Key Configuration Files
- `application.yml` - Main configuration with JWT settings
- `application-dev.yml` - Development profile settings
- `DataLoader.java` - Sample data initialization with password encoding
- `SecurityConfig.java` - Spring Security configuration
- `JwtUtil.java` - JWT token management

## 📁 **Project Structure**

```
src/main/java/com/example/eventregistration/
├── controller/          # REST API endpoints
│   ├── AuthController.java      # Authentication & user management
│   ├── EventController.java     # Event CRUD operations
│   └── EventRegistrationController.java  # Registration management
├── service/            # Business logic layer
│   ├── AuthService.java         # Authentication logic
│   ├── UserDetailsServiceImpl.java  # Spring Security user service
│   ├── EventService.java        # Event business logic
│   └── EventRegistrationService.java  # Registration business logic
├── repository/         # Data access layer
│   ├── UserRepository.java
│   ├── EventRepository.java
│   ├── EventRegistrationRepository.java
│   └── AuthorityRepository.java
├── entity/             # JPA entities
│   ├── User.java               # User entity with UserDetails
│   ├── Event.java              # Event entity
│   ├── EventRegistration.java  # Registration entity
│   ├── Authority.java          # User authorities
│   └── Role.java (enum)        # Role definitions
├── security/           # Security components
│   ├── JwtUtil.java            # JWT token utilities
│   └── JwtAuthenticationFilter.java  # JWT security filter
├── config/             # Configuration classes
│   ├── SecurityConfig.java     # Spring Security configuration
│   └── DataLoader.java         # Data initialization
├── dto/                # Data Transfer Objects
│   ├── LoginRequest.java
│   ├── JwtResponse.java
│   └── UserRegistrationDto.java
└── EventRegistrationSystemApplication.java
```

## 🎯 **Key Features Explained**

### 🔐 JWT Authentication System
- **Token Generation**: Secure JWT tokens with user roles embedded
- **Token Validation**: Automatic validation on each request
- **Role-based Authorization**: Method-level security with `@PreAuthorize`
- **Password Security**: BCrypt encryption for all user passwords
- **Stateless Sessions**: No server-side session storage

### 🛡️ Security Architecture
- **Spring Security Integration**: Complete authentication framework
- **Custom JWT Filter**: Processes tokens and sets authentication context
- **Authority Management**: Role-based access control (ADMIN/USER)
- **CORS Configuration**: Cross-origin request support
- **Method Security**: Endpoint-level authorization controls

### 📊 JSON Serialization Fix
- **Problem**: Circular references between entities causing infinite loops
- **Solution**: `@JsonIdentityInfo` annotations for clean, efficient JSON responses

### 👥 Role Management
- **Enum-based Roles**: `ROLE_USER`, `ROLE_ADMIN` for type safety
- **Authority Entity**: Links users to their roles with proper relationships
- **Admin Privileges**: Full system access including user management
- **User Restrictions**: Limited access to own data and public endpoints

### 💼 Business Logic
- **Capacity Management**: Prevents over-registration for events
- **Duplicate Prevention**: Users can only register once per event
- **Soft Deletes**: Events marked inactive instead of deletion
- **User Data Security**: Passwords filtered from API responses

### 🧪 Testing
- **Unit Tests**: Comprehensive service layer testing with JUnit 5 and Mockito
- **Integration Tests**: Full Spring context testing with real database
- **Security Tests**: JWT authentication and authorization testing
- **Test Coverage**: 8+ unit tests covering core authentication and user management
- **Error Scenarios**: Comprehensive negative test cases and exception handling

## 🔄 **API Response Examples**

### JWT Login Response
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIlJPTEVfQURNSU4iLCJST0xFX1VTRVIiXSwiaWF0IjoxNjk0NDc2ODAwLCJleHAiOjE2OTQ1NjMyMDB9...",
  "type": "Bearer",
  "username": "admin",
  "roles": ["ROLE_ADMIN", "ROLE_USER"],
  "expirationTime": 1694563200000
}
```

### User Response (Admin only)
```json
{
  "id": 1,
  "username": "admin",
  "email": "admin@example.com",
  "firstName": "Admin",
  "lastName": "User",
  "roles": ["ROLE_ADMIN", "ROLE_USER"],
  "enabled": true,
  "createdAt": "2025-09-11T01:46:12.044972"
}
```

### Event Response
```json
{
  "@id": 1,
  "id": 1,
  "name": "Spring Boot Workshop",
  "description": "Learn Spring Boot fundamentals",
  "eventDate": "2025-12-15T10:00:00",
  "location": "Tech Center, Room 101",
  "maxCapacity": 50,
  "currentRegistrations": 1,
  "registrationFee": 25.00,
  "isActive": true,
  "createdBy": 1
}
```

### Registration Response
```json
{
  "@id": 2,
  "id": 2,
  "event": 2,
  "user": 1,
  "registrationDate": "2025-09-11T00:22:35.386",
  "status": "CONFIRMED",
  "paymentStatus": "PENDING"
}
```

## 🚧 **Future Enhancements**

- [x] **Authentication**: JWT-based user authentication ✅
- [x] **Authorization**: Role-based access control ✅
- [x] **Unit Tests**: Comprehensive test coverage with JUnit/Mockito ✅
- [ ] **Email Notifications**: Event reminders and confirmations
- [ ] **Payment Integration**: Online payment processing
- [ ] **Frontend**: React/Angular web interface
- [ ] **PostgreSQL Migration**: Switch from H2 to PostgreSQL
- [ ] **Docker**: Containerization support
- [ ] **API Rate Limiting**: Request throttling
- [ ] **Audit Logging**: Track user actions and changes

## 🤝 **Contributing**

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 **License**

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 **Author**

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)
- Email: your.email@example.com

---

**Happy Coding! 🎉**