# API Documentation - Tekion Service Appointment Scheduler

## 📚 Overview

This document provides comprehensive information about the REST API documentation for the Tekion Service Appointment Scheduler application.

---

## 🚀 Accessing the API Documentation

### **Swagger UI (Interactive Documentation)**

**URL:** http://localhost:8080/swagger-ui.html

The Swagger UI provides an interactive interface where you can:
- ✅ Browse all available API endpoints
- ✅ View request/response schemas
- ✅ Test API endpoints directly from the browser
- ✅ See authentication requirements
- ✅ View role-based access control information

### **OpenAPI JSON Specification**

**URL:** http://localhost:8080/v3/api-docs

This endpoint returns the complete OpenAPI 3.0 specification in JSON format, which can be:
- Imported into API testing tools (Postman, Insomnia, etc.)
- Used for code generation
- Integrated with API gateways

---

## 🔐 Authentication

Most API endpoints require JWT authentication. Follow these steps:

### **1. Register or Login**

**Register a new user:**
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "password": "password123",
  "phone": "+1234567890"
}
```

**Login with existing user:**
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "admin@tekion.com",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "email": "admin@tekion.com",
  "firstName": "Admin",
  "lastName": "User",
  "role": "ADMIN"
}
```

### **2. Use the Token**

Include the JWT token in the `Authorization` header for all protected endpoints:

```bash
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## 📋 API Endpoints Summary

### **Authentication Endpoints**

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register a new user | ❌ No |
| POST | `/api/auth/login` | Login user | ❌ No |
| GET | `/api/auth/health` | Health check | ❌ No |

### **Appointment Endpoints**

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/appointments` | Get all appointments | All |
| GET | `/api/appointments/{id}` | Get appointment by ID | All |
| GET | `/api/appointments/customer/{customerId}` | Get appointments by customer | All |
| POST | `/api/appointments` | Create appointment | ADMIN, SERVICE_ADVISOR |
| PATCH | `/api/appointments/{id}/status` | Update appointment status | All |
| DELETE | `/api/appointments/{id}` | Delete appointment | ADMIN only |

### **Customer Endpoints**

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/customers` | Get all customers | All |
| GET | `/api/customers/{id}` | Get customer by ID | All |
| POST | `/api/customers` | Create customer | ADMIN, SERVICE_ADVISOR |
| PUT | `/api/customers/{id}` | Update customer | ADMIN, SERVICE_ADVISOR |
| DELETE | `/api/customers/{id}` | Delete customer | ADMIN only |

### **Vehicle Endpoints**

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/vehicles` | Get all vehicles | All |
| GET | `/api/vehicles/{id}` | Get vehicle by ID | All |
| GET | `/api/vehicles/customer/{customerId}` | Get vehicles by customer | All |
| POST | `/api/vehicles` | Create vehicle | ADMIN, SERVICE_ADVISOR |
| PUT | `/api/vehicles/{id}` | Update vehicle | ADMIN, SERVICE_ADVISOR |
| DELETE | `/api/vehicles/{id}` | Delete vehicle | ADMIN only |

### **AI Chat Assistant Endpoints**

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/chat` | Chat with AI assistant | All (authenticated) |
| DELETE | `/api/chat/session/{sessionId}` | Clear chat session | All (authenticated) |
| GET | `/api/chat/health` | Chat service health check | ❌ No auth |

---

## 🎯 Role-Based Access Control

The application implements role-based access control with four user roles:

### **ADMIN**
- ✅ Full access to all endpoints
- ✅ Can create, read, update, and delete all resources
- ✅ Can create appointments via AI assistant

### **SERVICE_ADVISOR**
- ✅ Can create and manage customers, vehicles, and appointments
- ✅ Can create appointments via AI assistant
- ❌ Cannot delete resources (except own appointments)

### **MANAGER**
- ✅ Can view all resources
- ✅ Can manage appointments (update status)
- ❌ Cannot create appointments via AI assistant (view only)
- ❌ Cannot create/delete resources

### **TECHNICIAN**
- ✅ Can view appointments
- ✅ Can update appointment status
- ❌ Cannot create appointments via AI assistant (view only)
- ❌ Cannot create/delete resources

---

## 🧪 Testing the API

### **Using Swagger UI**

1. Open http://localhost:8080/swagger-ui.html
2. Click on "Authorize" button (top right)
3. Enter your JWT token in the format: `Bearer <your-token>`
4. Click "Authorize"
5. Now you can test any endpoint by clicking "Try it out"

### **Using cURL**

**Example: Get all appointments**
```bash
curl -X GET "http://localhost:8080/api/appointments" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Example: Create an appointment**
```bash
curl -X POST "http://localhost:8080/api/appointments" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "123e4567-e89b-12d3-a456-426614174000",
    "vehicleId": "123e4567-e89b-12d3-a456-426614174001",
    "appointmentDate": "2026-02-25",
    "appointmentTime": "10:00:00",
    "serviceType": "Oil Change",
    "description": "Regular oil change service",
    "estimatedCost": 50.00,
    "estimatedDuration": 30
  }'
```

### **Using Postman**

1. Import the OpenAPI specification:
   - Click "Import" in Postman
   - Enter URL: `http://localhost:8080/v3/api-docs`
   - Click "Import"

2. Set up authentication:
   - Go to "Authorization" tab
   - Select "Bearer Token"
   - Paste your JWT token

3. Test endpoints directly from Postman

---

## 📊 Demo Credentials

Use these pre-configured demo accounts for testing:

| Role | Email | Password | Permissions |
|------|-------|----------|-------------|
| **ADMIN** | admin@tekion.com | admin123 | Full access |
| **SERVICE_ADVISOR** | john.advisor@tekion.com | advisor123 | Create/manage resources |
| **MANAGER** | sarah.manager@tekion.com | manager123 | View all, manage appointments |
| **TECHNICIAN** | mike.tech@tekion.com | tech123 | View appointments, update status |

---

## 🔧 Technical Implementation

### **Technologies Used**

- **SpringDoc OpenAPI**: 2.3.0
- **OpenAPI Specification**: 3.0.1
- **Swagger UI**: Embedded in SpringDoc

### **Configuration Files**

#### **1. OpenApiConfig.java**
Location: `backend/src/main/java/com/tekion/scheduler/config/OpenApiConfig.java`

Configures:
- API metadata (title, description, version)
- Contact information
- License information
- Server URLs
- Security schemes (JWT Bearer authentication)

#### **2. application.yml**
Location: `backend/src/main/resources/application.yml`

Swagger configuration:
```yaml
springdoc:
  api-docs:
    path: /v3/api-docs
    enabled: true
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    operationsSorter: method
    tagsSorter: alpha
    tryItOutEnabled: true
    filter: true
    displayRequestDuration: true
```

#### **3. SecurityConfig.java**
Location: `backend/src/main/java/com/tekion/scheduler/config/SecurityConfig.java`

Allows public access to Swagger endpoints:
```java
.requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
```

### **Annotations Used**

- `@Tag`: Groups endpoints by category
- `@Operation`: Describes endpoint functionality
- `@ApiResponses`: Documents possible HTTP responses
- `@Parameter`: Describes request parameters
- `@SecurityRequirement`: Indicates authentication requirements
- `@Schema`: Describes data models

---

## 📝 API Response Codes

| Code | Description |
|------|-------------|
| **200** | OK - Request successful |
| **201** | Created - Resource created successfully |
| **204** | No Content - Request successful, no content returned |
| **400** | Bad Request - Invalid input |
| **401** | Unauthorized - Authentication required or invalid token |
| **403** | Forbidden - Insufficient permissions |
| **404** | Not Found - Resource not found |
| **500** | Internal Server Error - Server error |

---

## 🎨 Swagger UI Features

### **Available Features:**

✅ **Interactive Testing**: Test endpoints directly from the browser
✅ **Request/Response Examples**: See sample data for all endpoints
✅ **Schema Validation**: View data model schemas and validation rules
✅ **Authentication**: Built-in JWT token management
✅ **Filtering**: Search and filter endpoints
✅ **Method Sorting**: Endpoints sorted by HTTP method
✅ **Tag Grouping**: Endpoints grouped by category
✅ **Request Duration**: See how long each request takes
✅ **Try It Out**: Execute real API calls with custom parameters

---

## 🚀 Quick Start Guide

### **Step 1: Start the Backend**
```bash
cd backend
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
mvn spring-boot:run
```

### **Step 2: Access Swagger UI**
Open your browser and navigate to:
```
http://localhost:8080/swagger-ui.html
```

### **Step 3: Authenticate**
1. Click "Authorize" button
2. Login using demo credentials to get JWT token
3. Enter token in format: `Bearer <token>`
4. Click "Authorize"

### **Step 4: Test Endpoints**
1. Select any endpoint
2. Click "Try it out"
3. Fill in required parameters
4. Click "Execute"
5. View the response

---

## 📚 Additional Resources

- **OpenAPI Specification**: http://localhost:8080/v3/api-docs
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **H2 Console**: http://localhost:8080/h2-console
- **Backend Health**: http://localhost:8080/api/health
- **Chat Health**: http://localhost:8080/api/chat/health

---

## ✅ Summary

✅ **Swagger UI is live** at http://localhost:8080/swagger-ui.html
✅ **OpenAPI 3.0 specification** available at http://localhost:8080/v3/api-docs
✅ **All endpoints documented** with descriptions, parameters, and responses
✅ **Role-based access control** clearly indicated
✅ **JWT authentication** integrated with "Authorize" button
✅ **Interactive testing** enabled for all endpoints
✅ **Demo credentials** provided for all user roles

---

**The API documentation is complete and ready to use!** 🎉

