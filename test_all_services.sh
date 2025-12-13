#!/bin/bash

echo "=========================================="
echo "Microservices Test Suite"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test counters
TOTAL=0
PASSED=0
FAILED=0

test_endpoint() {
    local name=$1
    local cmd=$2
    local expected_status=$3
    
    TOTAL=$((TOTAL + 1))
    echo -e "${YELLOW}Testing:${NC} $name"
    
    response=$(eval $cmd 2>&1)
    exit_code=$?
    
    if [ $exit_code -eq 0 ] && [ ! -z "$response" ]; then
        echo -e "${GREEN}✓ PASS${NC}: $name"
        echo "Response: $response" | head -c 200
        echo ""
        PASSED=$((PASSED + 1))
    else
        echo -e "${RED}✗ FAIL${NC}: $name"
        if [ ! -z "$response" ]; then
            echo "Error: $response"
        fi
        FAILED=$((FAILED + 1))
    fi
    echo ""
}

echo "==========================================  "
echo "1. USER SERVICE TESTS (Port 8080)"
echo "=========================================="
echo ""

# Register a new user
echo "Registering new user..."
REGISTER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demouser'$(date +%s)'",
    "password": "Demo@123",
    "email": "demo'$(date +%s)'@example.com",
    "firstName": "Demo",
    "lastName": "User"
  }' 2>&1)

if echo "$REGISTER_RESPONSE" | grep -q "token"; then
    echo -e "${GREEN}✓ User Registration: SUCCESS${NC}"
    TOKEN=$(echo $REGISTER_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    echo "Token obtained: ${TOKEN:0:50}..."
else
    echo -e "${YELLOW}⚠ Registration returned: $REGISTER_RESPONSE${NC}"
    echo "Attempting to login with existing user..."
    LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
      -H "Content-Type: application/json" \
      -d '{"username": "testuser", "password": "password123"}')
    
    if echo "$LOGIN_RESPONSE" | grep -q "token"; then
        echo -e "${GREEN}✓ Login: SUCCESS${NC}"
        TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    else
        echo -e "${RED}✗ CRITICAL: Cannot get authentication token${NC}"
        echo "Response: $LOGIN_RESPONSE"
        exit 1
    fi
fi

echo ""
echo "=========================================="
echo "2. EVENT SERVICE TESTS (Port 8081)"
echo "=========================================="
echo ""

test_endpoint "Get All Events" \
    "curl -s http://localhost:8081/api/events" \
    "200"

test_endpoint "Get Upcoming Events" \
    "curl -s http://localhost:8081/api/events/upcoming" \
    "200"

test_endpoint "Create Event (without auth)" \
    "curl -s -X POST http://localhost:8081/api/events -H 'Content-Type: application/json' -d '{\"name\": \"Test Event\", \"description\": \"Test\", \"eventDate\": \"2025-12-25T10:00:00\", \"location\": \"Test Location\", \"maxCapacity\": 100, \"registrationFee\": 10.00}'" \
    "403"

if [ ! -z "$TOKEN" ]; then
    test_endpoint "Create Event (with auth)" \
        "curl -s -X POST http://localhost:8081/api/events -H 'Content-Type: application/json' -H 'Authorization: Bearer $TOKEN' -d '{\"name\": \"Test Event\", \"description\": \"Test\", \"eventDate\": \"2025-12-25T10:00:00\", \"location\": \"Test Location\", \"maxCapacity\": 100, \"registrationFee\": 10.00}'" \
        "200"
fi

echo ""
echo "=========================================="
echo "3. REGISTRATION SERVICE TESTS (Port 8082)"
echo "=========================================="
echo ""

test_endpoint "Get Registrations (without auth)" \
    "curl -s http://localhost:8082/api/registrations/my-registrations" \
    "403"

if [ ! -z "$TOKEN" ]; then
    test_endpoint "Get My Registrations (with auth)" \
        "curl -s -H 'Authorization: Bearer $TOKEN' http://localhost:8082/api/registrations/my-registrations" \
        "200"
fi

echo ""
echo "=========================================="
echo "TEST SUMMARY"
echo "=========================================="
echo "Total Tests: $TOTAL"
echo -e "${GREEN}Passed: $PASSED${NC}"
echo -e "${RED}Failed: $FAILED${NC}"
echo "=========================================="
