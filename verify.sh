#!/bin/bash

# Base URLs
USER_SERVICE_URL="http://localhost:8080"
EVENT_SERVICE_URL="http://localhost:8081"
REGISTRATION_SERVICE_URL="http://localhost:8082"

echo "Registering User..."
REGISTER_RESPONSE=$(curl -s -X POST $USER_SERVICE_URL/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "email": "test@example.com",
    "firstName": "Test",
    "lastName": "User",
    "roles": ["ROLE_USER", "ROLE_ADMIN"]
  }')
echo "Registration Response: $REGISTER_RESPONSE"

echo "Testing User Service Login..."
LOGIN_RESPONSE=$(curl -s -X POST $USER_SERVICE_URL/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "testuser", "password": "password123"}')

echo "Login Response: $LOGIN_RESPONSE"

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
  echo "Failed to get token"
  exit 1
fi

echo "Token received: $TOKEN"

echo "Testing Create Event..."
EVENT_RESPONSE=$(curl -s -X POST $EVENT_SERVICE_URL/api/events \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "Test Event",
    "description": "This is a test event",
    "eventDate": "2025-12-25T10:00:00",
    "location": "Test Location",
    "maxCapacity": 100,
    "registrationFee": 10.00
  }')

echo "Create Event Response: $EVENT_RESPONSE"

EVENT_ID=$(echo $EVENT_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

if [ -z "$EVENT_ID" ]; then
  echo "Failed to create event"
  exit 1
fi

echo "Event created with ID: $EVENT_ID"

echo "Testing Registration..."
REGISTRATION_RESPONSE=$(curl -s -X POST $REGISTRATION_SERVICE_URL/api/registrations/events/$EVENT_ID \
  -H "Authorization: Bearer $TOKEN")

echo "Registration Response: $REGISTRATION_RESPONSE"
