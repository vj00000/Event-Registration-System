# 🚀 Event Registration System - Postman API Guide

## 📋 Overview
This guide helps you test all API endpoints of the Event Registration System using Postman collections.

## 🛠️ Setup Instructions

### 1. Import Collection & Environment
1. **Import Collection**: Import `Event-Registration-System.postman_collection.json`
2. **Import Environment**: Import `Event-Registration-System.postman_environment.json`
3. **Select Environment**: Choose "Event Registration System - Local" environment

### 2. Start Application
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev" -DskipTests=true
```

### 3. Verify Application is Running
```bash
curl http://localhost:8080/api/events
```

## 📚 API Endpoints Overview

### 🔐 Auth Controller (`/api/auth`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/login` | Login with username/password, get JWT token | ❌ No |
| POST | `/register` | Register new user, get JWT token | ❌ No |
| GET | `/check-username?username={username}` | Check if username exists | ❌ No |
| GET | `/check-email?email={email}` | Check if email exists | ❌ No |
| GET | `/users` | Get all users (Admin only) | ✅ JWT Token (ADMIN) |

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
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/events/{eventId}` | Register for event |
| GET | `/my-registrations` | Get current user's registrations |
| GET | `/events/{eventId}` | Get all registrations for event |
| DELETE | `/{registrationId}` | Cancel registration |

## 🧪 Testing Workflow

### 1. **Authentication (REQUIRED FIRST)**
1. **Login**: Run `Login` request to get JWT token
   - Uses admin credentials: `admin` / `admin123`
   - JWT token automatically stored in environment variable
   - Token valid for 24 hours
2. **Alternative**: Run `Register` to create new user and get token

### 2. **Basic Data Verification**
1. Run `Get All Users` - Verify sample data loaded (**Admin Only** - requires admin JWT token)
2. Run `Get All Events` - Check available events (requires JWT token)
3. Run `Check Username Exists` with "admin" - Should return `{"exists": true}`

> **⚠️ Important**: The "Get All Users" endpoint requires admin authentication. If you login as a regular user (e.g., `john_doe`), you'll get a `403 Forbidden` error. Always login as `admin` first to test this endpoint.

### 2. **Event Management**
1. **Create Event**: Use `Create Event` request
   - Creates new event with sample data
   - Note the returned `eventId` (automatically set as variable)
2. **Update Event**: Use `Update Event` request
   - Updates the newly created event
3. **Get Event Details**: Use `Get Event by ID`
   - Verify updated information
4. **Delete Event**: Use `Delete Event (Soft Delete)`
   - Marks event as inactive

### 3. **Registration Management**
1. **Register for Event**: Use `Register for Event`
   - Registers current user (admin) for event
   - Note the returned `registrationId`
2. **View My Registrations**: Use `Get My Registrations`
   - Shows all user's registrations
3. **View Event Attendees**: Use `Get Event Registrations`
   - Shows all registrations for specific event
4. **Cancel Registration**: Use `Cancel Registration`
   - Cancels the registration

## 🔧 Variables Used

### Collection Variables
- `baseUrl`: `http://localhost:8080`
- `eventId`: Dynamic (set from create event response)
- `registrationId`: Dynamic (set from registration response)

### Environment Variables
- `username`: `admin`
- `email`: `admin@example.com`

## 📊 Sample Request Bodies

### Create Event
```json
{
    "name": "New Workshop",
    "description": "A comprehensive workshop on modern development",
    "eventDate": "2025-12-25T14:00:00",
    "location": "Conference Room A",
    "maxCapacity": 30,
    "registrationFee": 50.00
}
```

### Update Event
```json
{
    "name": "Updated Workshop",
    "description": "An updated comprehensive workshop",
    "eventDate": "2025-12-26T15:00:00",
    "location": "Conference Room B",
    "maxCapacity": 40,
    "registrationFee": 60.00
}
```

## 🔍 Sample Responses

### Event Response (with @JsonIdentityInfo)
```json
{
    "@id": 1,
    "id": 1,
    "name": "Spring Boot Workshop",
    "description": "Learn the fundamentals of Spring Boot development",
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

## ✅ Automated Tests

The collection includes automated tests that:
- ✅ Verify response times are under 2 seconds
- ✅ Automatically set `eventId` from create event responses
- ✅ Automatically set `registrationId` from registration responses
- ✅ Validate JSON response structures

## 🚨 Common Issues & Solutions

### Issue: Connection Refused
**Solution**: Ensure Spring Boot application is running on port 8080

### Issue: 404 Not Found
**Solution**: Check if the endpoint path is correct and application is fully started

### Issue: Large JSON Responses
**Solution**: ✅ **FIXED** - Added `@JsonIdentityInfo` annotations to prevent circular references

### Issue: "Already Registered" Error
**Solution**: This is expected behavior - each user can only register once per event

## 🔄 Running All Tests

1. **Runner Collection**: Use Postman's Collection Runner
2. **Select Environment**: "Event Registration System - Local"
3. **Run Order**: 
   - Auth Controller tests first
   - Event Controller tests second  
   - Registration Controller tests last

## 📈 Performance Notes

- **Average Response Time**: < 200ms
- **Database**: H2 In-Memory (dev profile)
- **JSON Serialization**: Optimized with `@JsonIdentityInfo`
- **Pagination**: Supported for events endpoint

## 🎯 Next Steps

After testing with Postman:
1. **Add Authentication**: Implement JWT tokens
2. **Add Validation**: Enhanced input validation
3. **Add Security**: Role-based access control
4. **Add Tests**: Unit and integration tests

---

**Happy Testing! 🎉**
