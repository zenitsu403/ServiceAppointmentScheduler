# AI-Powered Service Appointment Scheduler
## Product Requirements Document (PRD)

**Project Name:** Tekion Service Appointment Scheduler  
**Version:** 1.0  
**Date:** February 23, 2026  
**Author:** Requirements AI  
**Status:** Draft  
**Timeline:** 2 Days (16 hours)

---

## 1. Executive Summary

### 1.1 Project Overview
The AI-Powered Service Appointment Scheduler is a full-stack web application designed to streamline automotive dealership service department operations. The system enables customers and service advisors to book, manage, and track vehicle service appointments through an intuitive interface enhanced with AI-powered natural language processing.

### 1.2 Business Objectives
- **Reduce appointment booking time** by 60% through AI automation
- **Improve customer experience** with 24/7 AI-powered booking capability
- **Increase service department efficiency** by automating scheduling workflows
- **Provide real-time visibility** into service department capacity and utilization
- **Align with Tekion's AI-first strategy** for automotive retail automation

### 1.3 Success Metrics
- Appointment booking completion rate > 90%
- AI chatbot accuracy for appointment creation > 85%
- Average booking time < 2 minutes
- System response time < 500ms for API calls
- Zero data loss for customer and appointment information

---

## 2. Stakeholders

### 2.1 Primary Users
- **Service Advisors:** Dealership staff managing appointments and customer interactions
- **Customers:** Vehicle owners booking service appointments
- **Service Managers:** Supervisors monitoring department performance

### 2.2 Secondary Users
- **Technicians:** View assigned appointments and service details
- **System Administrators:** Manage system configuration and user access

---

## 3. Functional Requirements

### 3.1 User Authentication & Authorization

#### 3.1.1 User Roles
- **Admin:** Full system access, user management, configuration
- **Service Advisor:** Create, read, update, delete appointments
- **Customer:** View and create own appointments (future phase)
- **Guest:** Access AI chatbot for appointment booking

#### 3.1.2 Authentication Features
- Email/password login for staff users
- Session management with JWT tokens
- Password reset functionality (basic)
- Role-based access control (RBAC)

**Priority:** P0 (Must Have)  
**Estimated Effort:** 3 hours

---

### 3.2 Appointment Management (CRUD Operations)

#### 3.2.1 Create Appointment
**User Story:** As a service advisor, I want to create new appointments so that I can schedule customer vehicles for service.

**Acceptance Criteria:**
- Form includes all required fields (see data model)
- Real-time validation of input fields
- Conflict detection for double-booking
- Confirmation message upon successful creation
- Error handling for failed submissions

#### 3.2.2 View Appointments
**User Story:** As a service advisor, I want to view all appointments so that I can see the service schedule.

**Acceptance Criteria:**
- Display appointments in list and calendar views
- Filter by date range, status, customer name, vehicle
- Sort by date, customer name, service type
- Pagination for large datasets (20 items per page)
- Quick search functionality

#### 3.2.3 Update Appointment
**User Story:** As a service advisor, I want to update appointment details so that I can accommodate customer changes.

**Acceptance Criteria:**
- Edit all appointment fields except ID and creation date
- Version tracking for audit trail
- Conflict detection on time changes
- Notification of changes (future: email/SMS)

#### 3.2.4 Delete/Cancel Appointment
**User Story:** As a service advisor, I want to cancel appointments so that I can manage no-shows and cancellations.

**Acceptance Criteria:**
- Soft delete (mark as cancelled, not permanent deletion)
- Cancellation reason field (optional)
- Confirmation dialog before cancellation
- Ability to restore cancelled appointments

**Priority:** P0 (Must Have)  
**Estimated Effort:** 6 hours

---

### 3.3 AI-Powered Natural Language Booking

#### 3.3.1 Chatbot Interface
**User Story:** As a customer, I want to book appointments using natural language so that I don't have to fill out complex forms.

**Acceptance Criteria:**
- Chat interface accessible from main dashboard
- Support for conversational appointment booking
- Extract key information: customer name, phone, email, vehicle details, service type, preferred date/time
- Handle ambiguous inputs with clarifying questions
- Confirm all details before creating appointment
- Fallback to human advisor if AI cannot process request

#### 3.3.2 Natural Language Understanding
**Supported Intents:**
- Book new appointment
- Check appointment availability
- Modify existing appointment
- Cancel appointment
- Get service information

**Example Conversations:**
```
User: "I need an oil change for my 2020 Honda Accord next Tuesday"
AI: "I'd be happy to help you schedule an oil change. I have availability next Tuesday, March 4th.
     What time works best for you - morning (9am-12pm) or afternoon (1pm-5pm)?"
User: "Morning around 10am"
AI: "Perfect! I have 10:00 AM available. Can I get your name, phone number, and email to complete the booking?"
```

**AI Capabilities:**
- Parse dates (relative: "tomorrow", "next week"; absolute: "March 15th")
- Extract vehicle information (year, make, model)
- Identify service types from descriptions
- Handle multi-turn conversations
- Maintain conversation context
- Graceful error handling

**Priority:** P0 (Must Have)
**Estimated Effort:** 4 hours

---

### 3.4 Calendar & Schedule Visualization

#### 3.4.1 Calendar View
**User Story:** As a service advisor, I want to see appointments in a calendar format so that I can visualize the schedule.

**Acceptance Criteria:**
- Day, week, and month views
- Color-coded by appointment status
- Click appointment to view details
- Drag-and-drop to reschedule (nice-to-have)
- Display service bay capacity indicators

#### 3.4.2 List View
**User Story:** As a service advisor, I want to see appointments in a list so that I can quickly scan upcoming services.

**Acceptance Criteria:**
- Sortable columns (date, customer, service type, status)
- Filterable by date range and status
- Quick actions (edit, cancel, complete)
- Export to CSV functionality

**Priority:** P0 (Must Have)
**Estimated Effort:** 3 hours

---

### 3.5 Customer Management

#### 3.5.1 Customer Database
**User Story:** As a service advisor, I want to store customer information so that I can quickly book repeat customers.

**Acceptance Criteria:**
- Store customer contact information
- Link multiple vehicles to one customer
- Search customers by name, phone, email
- Auto-populate customer data in appointment form
- View customer appointment history

#### 3.5.2 Vehicle Information
**User Story:** As a service advisor, I want to track vehicle details so that I can provide accurate service recommendations.

**Acceptance Criteria:**
- Store VIN, year, make, model, mileage
- Link vehicles to customers
- Service history per vehicle (future phase)

**Priority:** P1 (Should Have)
**Estimated Effort:** 2 hours

---

### 3.6 Analytics & Reporting

#### 3.6.1 Dashboard Metrics
**User Story:** As a service manager, I want to see key metrics so that I can monitor department performance.

**Acceptance Criteria:**
- Total appointments (today, this week, this month)
- Appointments by status (scheduled, in-progress, completed, cancelled)
- Appointments by service type
- Capacity utilization percentage
- Revenue projections (based on service type)

#### 3.6.2 Reports
- Daily appointment schedule (printable)
- Weekly performance summary
- Customer appointment history
- Service type distribution

**Priority:** P1 (Should Have)
**Estimated Effort:** 2 hours

---

## 4. Data Model

### 4.1 Core Entities

#### 4.1.1 User
```typescript
interface User {
  id: string (UUID)
  email: string (unique, required)
  password_hash: string (required)
  first_name: string (required)
  last_name: string (required)
  role: enum ['admin', 'service_advisor', 'customer']
  phone: string (optional)
  created_at: timestamp
  updated_at: timestamp
  last_login: timestamp
}
```

#### 4.1.2 Customer
```typescript
interface Customer {
  id: string (UUID)
  first_name: string (required)
  last_name: string (required)
  email: string (required, unique)
  phone: string (required)
  alternate_phone: string (optional)
  address: string (optional)
  city: string (optional)
  state: string (optional)
  zip_code: string (optional)
  notes: text (optional)
  created_at: timestamp
  updated_at: timestamp
}
```

#### 4.1.3 Vehicle
```typescript
interface Vehicle {
  id: string (UUID)
  customer_id: string (foreign key -> Customer)
  vin: string (optional, unique if provided)
  year: integer (required)
  make: string (required)
  model: string (required)
  color: string (optional)
  license_plate: string (optional)
  mileage: integer (optional)
  created_at: timestamp
  updated_at: timestamp
}
```

#### 4.1.4 Appointment
```typescript
interface Appointment {
  id: string (UUID)
  customer_id: string (foreign key -> Customer)
  vehicle_id: string (foreign key -> Vehicle)
  service_advisor_id: string (foreign key -> User, optional)
  appointment_date: date (required)
  appointment_time: time (required)
  service_type: enum (required) [
    'oil_change',
    'tire_rotation',
    'brake_service',
    'engine_diagnostic',
    'transmission_service',
    'general_inspection',
    'recall_service',
    'other'
  ]
  service_description: text (optional)
  estimated_duration: integer (minutes, default: 60)
  status: enum (required) [
    'scheduled',
    'confirmed',
    'in_progress',
    'completed',
    'cancelled',
    'no_show'
  ]
  estimated_cost: decimal (optional)
  actual_cost: decimal (optional)
  notes: text (optional)
  cancellation_reason: text (optional)
  created_at: timestamp
  updated_at: timestamp
  created_by: string (foreign key -> User)
}
```

#### 4.1.5 ChatConversation (for AI chatbot)
```typescript
interface ChatConversation {
  id: string (UUID)
  session_id: string (unique)
  customer_email: string (optional)
  appointment_id: string (foreign key -> Appointment, optional)
  status: enum ['active', 'completed', 'abandoned']
  created_at: timestamp
  updated_at: timestamp
}
```

#### 4.1.6 ChatMessage
```typescript
interface ChatMessage {
  id: string (UUID)
  conversation_id: string (foreign key -> ChatConversation)
  role: enum ['user', 'assistant', 'system']
  content: text (required)
  metadata: json (optional - extracted entities, intent, etc.)
  created_at: timestamp
}
```

### 4.2 Database Relationships
- One Customer → Many Vehicles (1:N)
- One Customer → Many Appointments (1:N)
- One Vehicle → Many Appointments (1:N)
- One User (Service Advisor) → Many Appointments (1:N)
- One ChatConversation → Many ChatMessages (1:N)
- One ChatConversation → One Appointment (1:1, optional)

### 4.3 Indexes
- `appointments.appointment_date` (for date range queries)
- `appointments.customer_id` (for customer lookup)
- `appointments.status` (for filtering)
- `customers.email` (for search)
- `customers.phone` (for search)
- `vehicles.customer_id` (for customer vehicles)

---

## 5. Non-Functional Requirements

### 5.1 Performance
- **Page Load Time:** < 2 seconds for initial load
- **API Response Time:** < 500ms for 95th percentile
- **Database Query Time:** < 200ms for complex queries
- **Concurrent Users:** Support 50+ simultaneous users
- **AI Response Time:** < 3 seconds for chatbot responses

### 5.2 Security
- **Authentication:** JWT-based with 24-hour expiration
- **Password Storage:** Bcrypt hashing (cost factor: 10)
- **HTTPS:** All communications encrypted in transit
- **Input Validation:** Server-side validation for all inputs
- **SQL Injection Prevention:** Parameterized queries only
- **XSS Prevention:** Input sanitization and output encoding
- **CORS:** Restricted to frontend domain only
- **Rate Limiting:** 100 requests per minute per IP

### 5.3 Scalability
- **Database:** PostgreSQL with connection pooling
- **Horizontal Scaling:** Stateless API design for load balancing
- **Caching:** Redis for session management (future)
- **CDN:** Static assets served via CDN (future)

### 5.4 Reliability
- **Uptime:** 99% availability target
- **Data Backup:** Daily automated backups
- **Error Logging:** Comprehensive error tracking
- **Graceful Degradation:** System functional without AI chatbot

### 5.5 Usability
- **Responsive Design:** Mobile, tablet, desktop support
- **Browser Support:** Chrome, Firefox, Safari, Edge (latest 2 versions)
- **Accessibility:** WCAG 2.1 Level A compliance (minimum)
- **Loading States:** Clear feedback for all async operations
- **Error Messages:** User-friendly, actionable error messages

### 5.6 Maintainability
- **Code Documentation:** JSDoc/TSDoc for all functions
- **API Documentation:** OpenAPI/Swagger specification
- **Version Control:** Git with semantic versioning
- **Code Style:** ESLint + Prettier configuration
- **Testing:** Unit tests for critical business logic

---

## 6. Technical Architecture

### 6.1 Technology Stack

#### 6.1.1 Frontend
- **Framework:** React 18+ with Vite
- **Language:** JavaScript (TypeScript optional for future)
- **UI Library:** Tailwind CSS + shadcn/ui components
- **State Management:** React Context API + useState/useReducer
- **HTTP Client:** Axios
- **Routing:** React Router v6
- **Calendar Component:** FullCalendar or React Big Calendar
- **Form Handling:** React Hook Form
- **Date Handling:** date-fns or Day.js

#### 6.1.2 Backend
- **Runtime:** Java 17+ LTS
- **Framework:** Spring Boot 3.x
- **Language:** Java
- **ORM:** Spring Data JPA with Hibernate
- **Authentication:** Spring Security with JWT
- **Validation:** Jakarta Bean Validation (Hibernate Validator)
- **API Documentation:** SpringDoc OpenAPI (Swagger)
- **Build Tool:** Maven or Gradle
- **Testing:** JUnit 5, Mockito, Spring Boot Test

#### 6.1.3 Database
- **Primary Database:** PostgreSQL 14+ (via Supabase)
- **Alternative:** H2 Database (for local development and testing)
- **Migration Tool:** Flyway or Liquibase
- **Connection Pooling:** HikariCP (default in Spring Boot)

#### 6.1.4 AI Integration
- **Model:** Llama 3.1 or Llama 3.2 (local deployment)
- **Framework:** Ollama (for local model serving)
- **Java Integration:** RestTemplate or WebClient for HTTP calls to Ollama API
- **Alternative:** LangChain4j (Java library for LLM integration)
- **Model Size:** 7B or 8B parameters (balance between performance and resource usage)
- **Inference:** Local CPU/GPU inference via Ollama REST API (port 11434)
- **Fallback:** Rule-based parser if model unavailable
- **System Requirements:**
  - Minimum 8GB RAM (16GB recommended for 8B model)
  - 5-10GB disk space for model storage
  - CPU: Modern multi-core processor (GPU optional but recommended)

#### 6.1.5 DevOps & Deployment
- **Version Control:** Git + GitHub
- **Package Manager:** Maven or Gradle
- **Environment Variables:** application.properties or application.yml
- **Deployment:** Vercel (frontend) + Railway/Render/AWS (backend)
- **Database Hosting:** Supabase (free tier)
- **AI Model Hosting:** Local server or Docker container with Ollama

### 6.2 System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                         Frontend (React)                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  Dashboard   │  │  Calendar    │  │  AI Chatbot  │      │
│  │  Component   │  │  Component   │  │  Component   │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│                          │                                   │
│                          │ HTTP/REST API                     │
└──────────────────────────┼───────────────────────────────────┘
                           │
┌──────────────────────────┼───────────────────────────────────┐
│                Backend (Spring Boot)                         │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              REST Controllers                         │   │
│  │  /auth  /appointments  /customers  /vehicles  /chat  │   │
│  └──────────────────────────────────────────────────────┘   │
│                          │                                   │
│  ┌──────────────┐  ┌─────┴──────┐  ┌──────────────────┐    │
│  │   Security   │  │  Service   │  │  AI Chat Service │    │
│  │  (JWT Auth)  │  │   Layer    │  │  (Llama via     │    │
│  │              │  │            │  │   Ollama)        │    │
│  └──────────────┘  └─────┬──────┘  └────────┬─────────┘    │
│                          │                   │               │
│                   ┌──────┴──────┐            │               │
│                   │ JPA/        │            │               │
│                   │ Hibernate   │            │               │
│                   └──────┬──────┘            │               │
└──────────────────────────┼───────────────────┼───────────────┘
                           │                   │
                  ┌────────┴────────┐   ┌──────┴──────────┐
                  │   PostgreSQL    │   │  Llama Model    │
                  │   (Supabase)    │   │  (Ollama Local) │
                  └─────────────────┘   └─────────────────┘
```

### 6.3 API Endpoints

#### 6.3.1 Authentication
```
POST   /api/auth/register          - Register new user
POST   /api/auth/login             - Login user
POST   /api/auth/logout            - Logout user
GET    /api/auth/me                - Get current user
POST   /api/auth/refresh           - Refresh JWT token
```

#### 6.3.2 Appointments
```
GET    /api/appointments           - List all appointments (with filters)
GET    /api/appointments/:id       - Get appointment by ID
POST   /api/appointments           - Create new appointment
PUT    /api/appointments/:id       - Update appointment
DELETE /api/appointments/:id       - Cancel appointment
GET    /api/appointments/calendar  - Get calendar view data
GET    /api/appointments/stats     - Get appointment statistics
```

#### 6.3.3 Customers
```
GET    /api/customers              - List all customers
GET    /api/customers/:id          - Get customer by ID
POST   /api/customers              - Create new customer
PUT    /api/customers/:id          - Update customer
DELETE /api/customers/:id          - Delete customer (soft delete)
GET    /api/customers/search       - Search customers by name/email/phone
GET    /api/customers/:id/appointments - Get customer appointment history
```

#### 6.3.4 Vehicles
```
GET    /api/vehicles               - List all vehicles
GET    /api/vehicles/:id           - Get vehicle by ID
POST   /api/vehicles               - Create new vehicle
PUT    /api/vehicles/:id           - Update vehicle
DELETE /api/vehicles/:id           - Delete vehicle
GET    /api/customers/:id/vehicles - Get vehicles for customer
```

#### 6.3.5 AI Chat
```
POST   /api/chat/message           - Send message to AI chatbot
POST   /api/chat/session           - Create new chat session
GET    /api/chat/session/:id       - Get chat session history
POST   /api/chat/confirm           - Confirm AI-created appointment
```

#### 6.3.6 Analytics
```
GET    /api/analytics/dashboard    - Get dashboard metrics
GET    /api/analytics/reports      - Get various reports
```

### 6.4 Request/Response Examples

#### Create Appointment (POST /api/appointments)
**Request:**
```json
{
  "customer_id": "uuid-123",
  "vehicle_id": "uuid-456",
  "appointment_date": "2026-03-15",
  "appointment_time": "10:00:00",
  "service_type": "oil_change",
  "service_description": "Regular oil change and filter replacement",
  "estimated_duration": 60,
  "notes": "Customer prefers synthetic oil"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "data": {
    "id": "uuid-789",
    "customer_id": "uuid-123",
    "vehicle_id": "uuid-456",
    "appointment_date": "2026-03-15",
    "appointment_time": "10:00:00",
    "service_type": "oil_change",
    "status": "scheduled",
    "created_at": "2026-02-23T10:30:00Z"
  },
  "message": "Appointment created successfully"
}
```

#### AI Chat Message (POST /api/chat/message)
**Request:**
```json
{
  "session_id": "session-123",
  "message": "I need an oil change for my 2020 Honda Accord tomorrow at 2pm"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "response": "I'd be happy to help you schedule an oil change for your 2020 Honda Accord tomorrow at 2:00 PM. To complete the booking, I'll need your name, phone number, and email address.",
    "extracted_data": {
      "service_type": "oil_change",
      "vehicle": {
        "year": 2020,
        "make": "Honda",
        "model": "Accord"
      },
      "preferred_date": "2026-02-24",
      "preferred_time": "14:00:00"
    },
    "intent": "book_appointment",
    "confidence": 0.95,
    "next_step": "collect_customer_info"
  }
}
```

---

## 7. User Interface Requirements

### 7.1 Design Principles
- **Clean & Modern:** Minimalist design with focus on functionality
- **Intuitive Navigation:** Clear hierarchy and logical flow
- **Consistent:** Uniform components, colors, and spacing
- **Accessible:** Keyboard navigation, screen reader support
- **Responsive:** Mobile-first approach

### 7.2 Color Scheme
- **Primary:** Blue (#2563EB) - Trust, professionalism
- **Secondary:** Gray (#64748B) - Neutral, modern
- **Success:** Green (#10B981) - Completed, confirmed
- **Warning:** Yellow (#F59E0B) - Pending, in-progress
- **Danger:** Red (#EF4444) - Cancelled, errors
- **Background:** White (#FFFFFF) / Light Gray (#F8FAFC)

### 7.3 Key Screens

#### 7.3.1 Dashboard (Home)
**Components:**
- Header with navigation and user menu
- Key metrics cards (today's appointments, this week, capacity)
- Quick actions (New Appointment, View Calendar)
- Recent appointments list
- AI chatbot widget (bottom-right corner)

#### 7.3.2 Appointments List
**Components:**
- Filter bar (date range, status, service type)
- Search box (customer name, vehicle)
- Data table with sortable columns
- Action buttons (View, Edit, Cancel)
- Pagination controls
- Export to CSV button

#### 7.3.3 Calendar View
**Components:**
- Calendar navigation (day/week/month toggle)
- Date picker
- Color-coded appointment blocks
- Click to view appointment details modal
- Capacity indicators per time slot

#### 7.3.4 Appointment Form (Create/Edit)
**Components:**
- Customer selection (dropdown with search)
- Vehicle selection (filtered by customer)
- Date picker
- Time picker (with availability indicators)
- Service type dropdown
- Service description textarea
- Estimated duration input
- Notes textarea
- Save and Cancel buttons

#### 7.3.5 AI Chatbot Interface
**Components:**
- Chat window (expandable/collapsible)
- Message history
- Input field with send button
- Typing indicator
- Suggested quick replies
- Appointment confirmation summary
- Close/minimize button

#### 7.3.6 Customer Management
**Components:**
- Customer list with search
- Add new customer button
- Customer detail view
- Vehicle list for customer
- Appointment history
- Edit customer form

---

## 8. AI Chatbot Specifications

### 8.1 Conversation Flow

#### 8.1.1 Appointment Booking Flow
```
1. Greeting & Intent Detection
   User: "I need to schedule a service"
   AI: "I'd be happy to help you schedule a service appointment.
        What type of service do you need?"

2. Service Type Collection
   User: "Oil change"
   AI: "Great! What vehicle will you be bringing in?"

3. Vehicle Information Collection
   User: "2020 Honda Accord"
   AI: "Perfect. When would you like to bring in your 2020 Honda Accord?"

4. Date/Time Collection
   User: "Next Tuesday around 10am"
   AI: "I have availability on Tuesday, March 4th at 10:00 AM.
        Can I get your contact information to complete the booking?"

5. Customer Information Collection
   User: "John Smith, 555-1234, john@email.com"
   AI: "Thank you, John! Let me confirm your appointment:
        - Service: Oil Change
        - Vehicle: 2020 Honda Accord
        - Date/Time: Tuesday, March 4th at 10:00 AM
        - Contact: john@email.com, 555-1234

        Is this correct?"

6. Confirmation
   User: "Yes"
   AI: "Perfect! Your appointment has been booked. You'll receive a
        confirmation email shortly. Is there anything else I can help you with?"
```

### 8.2 AI Prompt Engineering

#### 8.2.1 System Prompt
```
You are a helpful service appointment scheduling assistant for an automotive dealership.
Your role is to help customers book service appointments through natural conversation.

CAPABILITIES:
- Book new service appointments
- Check appointment availability
- Answer questions about services offered
- Collect customer and vehicle information

SERVICES OFFERED:
- Oil Change (60 min, $50-80)
- Tire Rotation (45 min, $30-50)
- Brake Service (90 min, $150-300)
- Engine Diagnostic (60 min, $100-150)
- Transmission Service (120 min, $200-400)
- General Inspection (30 min, $40-60)

BUSINESS HOURS:
Monday-Friday: 8:00 AM - 6:00 PM
Saturday: 9:00 AM - 4:00 PM
Sunday: Closed

GUIDELINES:
1. Be friendly, professional, and concise
2. Extract information naturally through conversation
3. Confirm all details before creating appointment
4. If unsure, ask clarifying questions
5. If unable to help, offer to connect with a service advisor
6. Always provide appointment confirmation summary

REQUIRED INFORMATION:
- Customer: First name, last name, phone, email
- Vehicle: Year, make, model
- Service: Type of service needed
- Timing: Preferred date and time
```

### 8.3 Entity Extraction

The AI should extract and structure the following entities:

**Customer Information:**
- `first_name`: string
- `last_name`: string
- `phone`: string (format: XXX-XXX-XXXX)
- `email`: string (validated format)

**Vehicle Information:**
- `year`: integer (1900-2026)
- `make`: string (e.g., "Honda", "Toyota")
- `model`: string (e.g., "Accord", "Camry")
- `color`: string (optional)

**Appointment Details:**
- `service_type`: enum (oil_change, tire_rotation, etc.)
- `preferred_date`: date (YYYY-MM-DD)
- `preferred_time`: time (HH:MM:SS)
- `additional_notes`: string (optional)

### 8.4 Ollama Integration Details

#### 8.4.1 Ollama Setup
**Installation:**
```bash
# macOS/Linux
curl -fsSL https://ollama.com/install.sh | sh

# Windows
# Download from https://ollama.com/download

# Pull Llama model
ollama pull llama3.1:8b
# or
ollama pull llama3.2:8b
```

**Starting Ollama:**
```bash
ollama serve  # Starts on http://localhost:11434
```

#### 8.4.2 Ollama REST API Integration
**Endpoint:** `POST http://localhost:11434/api/generate`

**Request Format:**
```json
{
  "model": "llama3.1:8b",
  "prompt": "System: [system prompt]\n\nUser: I need an oil change\n\nAssistant:",
  "stream": false,
  "options": {
    "temperature": 0.7,
    "top_p": 0.9,
    "max_tokens": 500
  }
}
```

**Response Format:**
```json
{
  "model": "llama3.1:8b",
  "created_at": "2026-02-23T10:00:00Z",
  "response": "I'd be happy to help you schedule an oil change...",
  "done": true
}
```

#### 8.4.3 Spring Boot Service Implementation
**LlamaService.java Example:**
```java
@Service
public class LlamaService {
    private final RestTemplate restTemplate;
    private final String ollamaUrl = "http://localhost:11434/api/generate";

    public String generateResponse(String prompt, List<ChatMessage> history) {
        // Build conversation context
        String fullPrompt = buildPromptWithHistory(prompt, history);

        // Create request
        Map<String, Object> request = new HashMap<>();
        request.put("model", "llama3.1:8b");
        request.put("prompt", fullPrompt);
        request.put("stream", false);

        // Call Ollama API
        ResponseEntity<Map> response = restTemplate.postForEntity(
            ollamaUrl, request, Map.class
        );

        return (String) response.getBody().get("response");
    }
}
```

### 8.5 Error Handling

**Scenarios:**
1. **Ambiguous Date:** "next week" → Ask for specific day
2. **Unavailable Time:** Suggest nearest available slots
3. **Invalid Vehicle:** Ask for clarification
4. **Missing Information:** Politely request missing details
5. **Ollama Unavailable:** Fall back to rule-based parser or show error message
6. **Model Loading:** Handle initial model load time (first request may be slow)

---

## 9. Implementation Timeline (2 Days)

### Day 1: Backend + Database Foundation (8 hours)

#### Hour 1-2: Project Setup & Database
- [ ] Initialize Git repository
- [ ] Set up Spring Boot project (Spring Initializr with dependencies)
  - [ ] Spring Web, Spring Data JPA, Spring Security, PostgreSQL Driver
  - [ ] Validation, Lombok, SpringDoc OpenAPI
- [ ] Configure Supabase PostgreSQL database connection
- [ ] Create JPA entity classes (User, Customer, Vehicle, Appointment)
- [ ] Set up Flyway/Liquibase migrations
- [ ] Create database schema and run migrations
- [ ] Create data seeder class for sample data (5 customers, 10 appointments)

#### Hour 3-4: Authentication & Core API
- [ ] Implement Spring Security with JWT authentication
- [ ] Create UserDetailsService implementation
- [ ] Create JWT utility class (token generation, validation)
- [ ] Create authentication filter and security configuration
- [ ] Create AuthController (register, login endpoints)
- [ ] Create DTOs for authentication requests/responses
- [ ] Test authentication endpoints with Postman

#### Hour 5-6: Appointment & Customer APIs
- [ ] Create repository interfaces (JpaRepository for each entity)
- [ ] Create service layer classes (AppointmentService, CustomerService, VehicleService)
- [ ] Create REST controllers with CRUD endpoints
- [ ] Implement filtering, sorting, pagination using Spring Data specifications
- [ ] Add request/response DTOs with validation annotations
- [ ] Implement exception handling with @ControllerAdvice
- [ ] Test all endpoints with Postman/Thunder Client

#### Hour 7-8: AI Integration Setup
- [ ] Install and configure Ollama locally
- [ ] Pull Llama 3.1 or 3.2 model (ollama pull llama3.1:8b)
- [ ] Create LlamaService class to interact with Ollama REST API
- [ ] Implement conversation handler with prompt engineering
- [ ] Create ChatController for chat endpoints
- [ ] Test AI responses with sample appointment booking scenarios
- [ ] Implement entity extraction logic from Llama responses

**Deliverables:** Fully functional Spring Boot REST API with JWT authentication and local Llama integration

---

### Day 2: Frontend + AI Integration (8 hours)

#### Hour 1-2: Frontend Setup & Layout
- [ ] Initialize React + Vite project
- [ ] Install dependencies (Tailwind, React Router, Axios)
- [ ] Create layout components (Header, Sidebar, Footer)
- [ ] Set up routing structure
- [ ] Create authentication context

#### Hour 3-4: Core UI Components
- [ ] Build Dashboard page with metrics cards
- [ ] Create Appointments List component
- [ ] Build Appointment Form (Create/Edit)
- [ ] Implement Customer selection dropdown
- [ ] Add loading states and error handling

#### Hour 5-6: Calendar View & AI Chatbot
- [ ] Integrate calendar library (FullCalendar/React Big Calendar)
- [ ] Display appointments on calendar
- [ ] Build AI Chatbot UI component
- [ ] Connect chatbot to backend API
- [ ] Implement conversation flow

#### Hour 7-8: Polish & Testing
- [ ] Add responsive design tweaks
- [ ] Implement analytics dashboard
- [ ] Test all user flows
- [ ] Fix bugs and edge cases
- [ ] Create demo data
- [ ] Prepare presentation/demo

**Deliverables:** Complete full-stack application ready for demo

---

## 10. Testing Strategy

### 10.1 Backend Testing
- **Unit Tests:** Business logic functions (entity extraction, validation)
- **Integration Tests:** API endpoints with database
- **Manual Testing:** Postman collection for all endpoints

### 10.2 Frontend Testing
- **Manual Testing:** User flow testing for all features
- **Browser Testing:** Chrome, Firefox, Safari
- **Responsive Testing:** Mobile, tablet, desktop viewports

### 10.3 AI Testing
- **Conversation Testing:** Test various booking scenarios
- **Edge Cases:** Ambiguous inputs, missing information
- **Fallback Testing:** Verify graceful degradation

---

## 11. Deployment Strategy

### 11.1 Development Environment
- **Frontend:** `npm run dev` (Vite dev server on port 5173)
- **Backend:** `mvn spring-boot:run` or `./gradlew bootRun` (Spring Boot on port 8080)
- **Database:** Supabase cloud instance
- **AI Model:** Ollama running locally (default port 11434)

### 11.2 Production Deployment (Optional)
- **Frontend:** Vercel (automatic deployment from Git)
- **Backend:** Railway, Render, or AWS Elastic Beanstalk (with Docker)
- **Database:** Supabase (production instance)
- **AI Model:** Dockerized Ollama container or dedicated GPU server
- **Environment Variables:** application.properties or application.yml (Spring Boot)

---

## 12. Future Enhancements (Post-MVP)

### 12.1 Phase 2 Features
- Email/SMS notifications for appointments
- Customer self-service portal
- Technician assignment and tracking
- Service history and recommendations
- Payment processing integration
- Multi-location support

### 12.2 Phase 3 Features
- Mobile app (React Native)
- Advanced analytics and reporting
- Integration with Tekion DMS
- MCP server for AI assistant integration
- Automated appointment reminders
- Customer feedback and ratings

---

## 13. Risk Assessment & Mitigation

### 13.1 Technical Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| AI API rate limits | High | Medium | Implement caching, fallback to rule-based |
| Database performance | Medium | Low | Use indexes, connection pooling |
| Time constraint | High | High | Strict scope management, MVP focus |
| Third-party API downtime | Medium | Low | Graceful degradation, error messages |

### 13.2 Scope Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Feature creep | High | High | Stick to P0 requirements only |
| Over-engineering | Medium | Medium | Use simple, proven solutions |
| Insufficient testing time | Medium | High | Test continuously during development |

---

## 14. Success Criteria

### 14.1 Minimum Viable Product (MVP) Checklist
- [ ] User can log in as service advisor
- [ ] User can create appointments manually
- [ ] User can view appointments in list and calendar views
- [ ] User can edit and cancel appointments
- [ ] AI chatbot can book appointments via natural language
- [ ] Dashboard displays key metrics
- [ ] System is responsive on mobile and desktop
- [ ] All data persists in database
- [ ] No critical bugs or crashes

### 14.2 Demo Readiness
- [ ] Sample data populated (10+ appointments)
- [ ] AI chatbot responds accurately to test scenarios
- [ ] UI is polished and professional
- [ ] Application runs without errors
- [ ] README with setup instructions
- [ ] Live demo URL (if deployed)

---

## 15. Documentation Requirements

### 15.1 Technical Documentation
- **README.md:** Setup instructions, tech stack, features
- **API.md:** API endpoint documentation
- **DATABASE.md:** Schema diagram and relationships
- **DEPLOYMENT.md:** Deployment instructions

### 15.2 User Documentation
- **USER_GUIDE.md:** How to use the application
- **AI_CHATBOT_GUIDE.md:** How to interact with AI assistant

---

## 16. Appendix

### 16.1 Glossary
- **Service Advisor:** Dealership staff member who manages customer service appointments
- **Service Bay:** Physical location where vehicle service is performed
- **VIN:** Vehicle Identification Number (unique 17-character code)
- **DMS:** Dealer Management System
- **MCP:** Model Context Protocol

### 16.2 References
- Tekion AI Agents: https://tekion.com/blog/tekion-launches-ai-agents-on-its-platform-boosting-business-value-for-automotive-retail
- Model Context Protocol: https://modelcontextprotocol.io/
- OpenAI API Documentation: https://platform.openai.com/docs
- Anthropic Claude API: https://docs.anthropic.com/

### 16.3 Contact Information
- **Project Owner:** Intern Developer
- **Timeline:** February 23-24, 2026 (2 days)
- **Repository:** /Users/mukunda/Reimagine-tekion

---

**Document Version:** 1.0
**Last Updated:** February 23, 2026
**Status:** Ready for Implementation

