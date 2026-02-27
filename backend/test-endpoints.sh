#!/bin/bash

# AI-Powered Service Appointment Scheduler - Backend API Testing Script
# This script tests all REST endpoints to ensure they work correctly

BASE_URL="http://localhost:8080"
TOKEN=""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "=========================================="
echo "Backend API Testing - Starting"
echo "=========================================="
echo ""

# Test counter
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# Function to print test result
print_result() {
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ PASS${NC}: $2"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}✗ FAIL${NC}: $2"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
}

echo "=========================================="
echo "1. AUTHENTICATION ENDPOINTS"
echo "=========================================="

# Test 1: Health Check
echo -n "Testing health endpoint... "
RESPONSE=$(curl -s -w "\n%{http_code}" $BASE_URL/api/auth/health)
HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
BODY=$(echo "$RESPONSE" | sed '$d')
if [ "$HTTP_CODE" = "200" ] && [ "$BODY" = "OK" ]; then
    print_result 0 "Health check endpoint"
else
    print_result 1 "Health check endpoint (HTTP $HTTP_CODE)"
fi

# Test 2: Register new user
echo -n "Testing user registration... "
# Use unique email with timestamp to avoid conflicts
TIMESTAMP=$(date +%s)
REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $BASE_URL/api/auth/register \
  -H "Content-Type: application/json" \
  -d "{
    \"firstName\": \"John\",
    \"lastName\": \"Doe\",
    \"email\": \"john.doe.$TIMESTAMP@tekion.com\",
    \"password\": \"SecurePass123!\",
    \"phone\": \"+1-555-0100\",
    \"role\": \"SERVICE_ADVISOR\"
  }")
HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n 1)
BODY=$(echo "$REGISTER_RESPONSE" | sed '$d')
if [ "$HTTP_CODE" = "200" ]; then
    TOKEN=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])" 2>/dev/null)
    print_result 0 "User registration"
    echo "   Token: ${TOKEN:0:50}..."
    TEST_EMAIL="john.doe.$TIMESTAMP@tekion.com"
else
    print_result 1 "User registration (HTTP $HTTP_CODE)"
    echo "   Response: $BODY"
    # Fallback to existing user for login test
    TEST_EMAIL="john.doe@tekion.com"
fi

# Test 3: Login
echo -n "Testing user login... "
LOGIN_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $BASE_URL/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{
    \"email\": \"$TEST_EMAIL\",
    \"password\": \"SecurePass123!\"
  }")
HTTP_CODE=$(echo "$LOGIN_RESPONSE" | tail -n 1)
BODY=$(echo "$LOGIN_RESPONSE" | sed '$d')
if [ "$HTTP_CODE" = "200" ]; then
    TOKEN=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])" 2>/dev/null)
    print_result 0 "User login"
    echo "   Token extracted: ${#TOKEN} characters"
else
    print_result 1 "User login (HTTP $HTTP_CODE)"
fi

echo ""
echo "=========================================="
echo "2. CUSTOMER ENDPOINTS"
echo "=========================================="

# Test 4: Create Customer
echo -n "Testing create customer... "
CUSTOMER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $BASE_URL/api/customers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d "{
    \"firstName\": \"Alice\",
    \"lastName\": \"Smith\",
    \"email\": \"alice.smith.$TIMESTAMP@example.com\",
    \"phone\": \"+1-555-0101\",
    \"address\": \"123 Main St, San Francisco, CA 94102\"
  }")
HTTP_CODE=$(echo "$CUSTOMER_RESPONSE" | tail -n 1)
BODY=$(echo "$CUSTOMER_RESPONSE" | sed '$d')
if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "201" ]; then
    CUSTOMER_ID=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['id'])" 2>/dev/null)
    print_result 0 "Create customer"
    echo "   Customer ID: $CUSTOMER_ID"
else
    print_result 1 "Create customer (HTTP $HTTP_CODE)"
    echo "   Response: $BODY"
fi

# Test 5: Get All Customers
echo -n "Testing get all customers... "
GET_CUSTOMERS_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET $BASE_URL/api/customers \
  -H "Authorization: Bearer $TOKEN")
HTTP_CODE=$(echo "$GET_CUSTOMERS_RESPONSE" | tail -n 1)
if [ "$HTTP_CODE" = "200" ]; then
    print_result 0 "Get all customers"
else
    print_result 1 "Get all customers (HTTP $HTTP_CODE)"
fi

# Test 6: Get Customer by ID
if [ -n "$CUSTOMER_ID" ]; then
    echo -n "Testing get customer by ID... "
    GET_CUSTOMER_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET $BASE_URL/api/customers/$CUSTOMER_ID \
      -H "Authorization: Bearer $TOKEN")
    HTTP_CODE=$(echo "$GET_CUSTOMER_RESPONSE" | tail -n 1)
    if [ "$HTTP_CODE" = "200" ]; then
        print_result 0 "Get customer by ID"
    else
        print_result 1 "Get customer by ID (HTTP $HTTP_CODE)"
    fi
fi

echo ""
echo "=========================================="
echo "3. VEHICLE ENDPOINTS"
echo "=========================================="

# Test 7: Create Vehicle
if [ -n "$CUSTOMER_ID" ]; then
    echo -n "Testing create vehicle... "
    VEHICLE_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $BASE_URL/api/vehicles \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $TOKEN" \
      -d "{
        \"customerId\": \"$CUSTOMER_ID\",
        \"make\": \"Toyota\",
        \"model\": \"Camry\",
        \"year\": 2022,
        \"vin\": \"1HGBH41JXMN$TIMESTAMP\",
        \"licensePlate\": \"ABC$TIMESTAMP\",
        \"color\": \"Silver\",
        \"mileage\": 15000
      }")
    HTTP_CODE=$(echo "$VEHICLE_RESPONSE" | tail -n 1)
    BODY=$(echo "$VEHICLE_RESPONSE" | sed '$d')
    if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "201" ]; then
        VEHICLE_ID=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['id'])" 2>/dev/null)
        print_result 0 "Create vehicle"
        echo "   Vehicle ID: $VEHICLE_ID"
    else
        print_result 1 "Create vehicle (HTTP $HTTP_CODE)"
        echo "   Response: $BODY"
    fi
fi

# Test 8: Get All Vehicles
echo -n "Testing get all vehicles... "
GET_VEHICLES_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET $BASE_URL/api/vehicles \
  -H "Authorization: Bearer $TOKEN")
HTTP_CODE=$(echo "$GET_VEHICLES_RESPONSE" | tail -n 1)
if [ "$HTTP_CODE" = "200" ]; then
    print_result 0 "Get all vehicles"
else
    print_result 1 "Get all vehicles (HTTP $HTTP_CODE)"
fi

echo ""
echo "=========================================="
echo "4. APPOINTMENT ENDPOINTS"
echo "=========================================="

# Test 9: Create Appointment
if [ -n "$CUSTOMER_ID" ] && [ -n "$VEHICLE_ID" ]; then
    echo -n "Testing create appointment... "
    APPOINTMENT_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $BASE_URL/api/appointments \
      -H "Content-Type: application/json" \
      -H "Authorization: Bearer $TOKEN" \
      -d "{
        \"customerId\": \"$CUSTOMER_ID\",
        \"vehicleId\": \"$VEHICLE_ID\",
        \"appointmentDate\": \"2026-02-25\",
        \"appointmentTime\": \"10:00:00\",
        \"serviceType\": \"Oil Change\",
        \"description\": \"Regular oil change and filter replacement\",
        \"estimatedCost\": 75.00,
        \"estimatedDuration\": 60
      }")
    HTTP_CODE=$(echo "$APPOINTMENT_RESPONSE" | tail -n 1)
    BODY=$(echo "$APPOINTMENT_RESPONSE" | sed '$d')
    if [ "$HTTP_CODE" = "200" ] || [ "$HTTP_CODE" = "201" ]; then
        APPOINTMENT_ID=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['id'])" 2>/dev/null)
        print_result 0 "Create appointment"
        echo "   Appointment ID: $APPOINTMENT_ID"
    else
        print_result 1 "Create appointment (HTTP $HTTP_CODE)"
        echo "   Response: $BODY"
    fi
fi

# Test 10: Get All Appointments
echo -n "Testing get all appointments... "
GET_APPOINTMENTS_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET $BASE_URL/api/appointments \
  -H "Authorization: Bearer $TOKEN")
HTTP_CODE=$(echo "$GET_APPOINTMENTS_RESPONSE" | tail -n 1)
if [ "$HTTP_CODE" = "200" ]; then
    print_result 0 "Get all appointments"
else
    print_result 1 "Get all appointments (HTTP $HTTP_CODE)"
fi

echo ""
echo "=========================================="
echo "5. CHAT/AI ENDPOINTS"
echo "=========================================="

# Test 11: Chat Health Check
echo -n "Testing chat health endpoint... "
CHAT_HEALTH_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET $BASE_URL/api/chat/health)
HTTP_CODE=$(echo "$CHAT_HEALTH_RESPONSE" | tail -n 1)
BODY=$(echo "$CHAT_HEALTH_RESPONSE" | sed '$d')
if [ "$HTTP_CODE" = "200" ]; then
    print_result 0 "Chat health check"
else
    print_result 1 "Chat health check (HTTP $HTTP_CODE)"
fi

# Test 12: Send Chat Message
echo -n "Testing send chat message... "
CHAT_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $BASE_URL/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Hello, I need to book a service appointment for my car."
  }')
HTTP_CODE=$(echo "$CHAT_RESPONSE" | tail -n 1)
BODY=$(echo "$CHAT_RESPONSE" | sed '$d')
if [ "$HTTP_CODE" = "200" ]; then
    SESSION_ID=$(echo "$BODY" | python3 -c "import sys, json; print(json.load(sys.stdin)['sessionId'])" 2>/dev/null)
    print_result 0 "Send chat message"
    echo "   Session ID: $SESSION_ID"
else
    print_result 1 "Send chat message (HTTP $HTTP_CODE)"
    echo "   Response: $BODY"
fi

echo ""
echo "=========================================="
echo "TEST SUMMARY"
echo "=========================================="
echo "Total Tests: $TOTAL_TESTS"
echo -e "${GREEN}Passed: $PASSED_TESTS${NC}"
echo -e "${RED}Failed: $FAILED_TESTS${NC}"
SUCCESS_RATE=$((PASSED_TESTS * 100 / TOTAL_TESTS))
echo "Success Rate: $SUCCESS_RATE%"
echo "=========================================="

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}✓ ALL TESTS PASSED!${NC}"
    exit 0
else
    echo -e "${YELLOW}⚠ Some tests failed. Please review the output above.${NC}"
    exit 1
fi

