# 🚗 AI-Powered Service Appointment Scheduler

> A modern full-stack web application for automotive dealership service departments with AI-powered natural language booking.

[![React](https://img.shields.io/badge/React-18+-61DAFB?logo=react)](https://react.dev)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17+-007396?logo=openjdk)](https://openjdk.org)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14+-4169E1?logo=postgresql)](https://www.postgresql.org)
[![Llama](https://img.shields.io/badge/Llama-3.1/3.2-FF6F00)](https://ollama.com)

---

## 📖 Overview

This project is a **2-day intern challenge** to reimagine Tekion's workflow automation for automotive dealerships. It demonstrates:

- ✅ Full-stack development (React + Spring Boot + PostgreSQL)
- ✅ Local AI/LLM integration (Llama via Ollama) for natural language processing
- ✅ RESTful API design and implementation
- ✅ Modern UI/UX with responsive design
- ✅ Real-world business problem solving

**Built for:** Tekion Internship Program  
**Timeline:** 2 Days (16 hours)  
**Status:** Requirements & Planning Phase

---

## 🎯 Key Features

### 1. 📅 Appointment Management
- Create, view, update, and cancel service appointments
- List view with advanced filtering and search
- Calendar visualization (day/week/month views)
- Real-time status tracking

### 2. 🤖 AI-Powered Chatbot
- Natural language appointment booking
- Intelligent entity extraction (customer, vehicle, date/time)
- Multi-turn conversational flow
- Automatic appointment creation from chat

### 3. 👥 Customer & Vehicle Management
- Customer database with contact information
- Vehicle tracking (year, make, model, VIN)
- Appointment history per customer
- Quick customer lookup and selection

### 4. 📊 Analytics Dashboard
- Real-time metrics (today, this week, this month)
- Service type distribution
- Capacity utilization tracking
- Performance insights

### 5. 🔐 Secure Authentication
- JWT-based authentication
- Role-based access control (Admin, Service Advisor)
- Secure password hashing

---

## 🏗️ Technology Stack

### Frontend
- **Framework:** React 18 with Vite
- **Styling:** Tailwind CSS
- **Routing:** React Router v6
- **HTTP Client:** Axios
- **Calendar:** React Big Calendar
- **Forms:** React Hook Form

### Backend
- **Runtime:** Java 17+ LTS
- **Framework:** Spring Boot 3.x
- **ORM:** Spring Data JPA with Hibernate
- **Authentication:** Spring Security with JWT
- **Validation:** Jakarta Bean Validation
- **Build Tool:** Maven or Gradle

### Database
- **Database:** PostgreSQL 14+
- **Hosting:** Supabase (free tier)
- **Migrations:** Flyway or Liquibase

### AI Integration
- **Model:** Llama 3.1 or Llama 3.2 (7B/8B parameters)
- **Framework:** Ollama (local model serving)
- **Use Case:** Natural language appointment booking
- **Requirements:** 8GB+ RAM, 5-10GB disk space

---

## 📁 Project Structure

```
tekion-scheduler/
├── backend/                           # Spring Boot API
│   ├── src/main/java/com/tekion/scheduler/
│   │   ├── controller/               # REST controllers
│   │   ├── service/                  # Business logic, AI service
│   │   ├── repository/               # JPA repositories
│   │   ├── entity/                   # JPA entities
│   │   ├── dto/                      # Data transfer objects
│   │   ├── config/                   # Security, Ollama config
│   │   ├── exception/                # Exception handlers
│   │   └── SchedulerApplication.java # Entry point
│   ├── src/main/resources/
│   │   ├── application.yml           # Configuration
│   │   └── db/migration/             # Flyway migrations
│   └── pom.xml                       # Maven dependencies
│
├── frontend/                          # React + Vite app
│   ├── src/
│   │   ├── components/               # Reusable UI components
│   │   ├── pages/                    # Page components
│   │   ├── context/                  # React context (auth, etc.)
│   │   ├── services/                 # API client
│   │   └── App.jsx                   # Main app component
│   └── package.json
│
├── docs/                              # Documentation
│   ├── REQUIREMENTS.md                # Detailed requirements (1000+ lines)
│   ├── QUICK_START_GUIDE.md          # Step-by-step implementation guide
│   └── PROJECT_SUMMARY.md            # Executive summary
│
└── README.md                         # This file
```

---

## 🚀 Quick Start

### Prerequisites
- Java 17+ LTS
- Maven or Gradle
- PostgreSQL database (or Supabase account)
- Ollama installed locally

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd tekion-scheduler
```

2. **Install and Start Ollama**
```bash
# Install Ollama (macOS/Linux)
curl -fsSL https://ollama.com/install.sh | sh

# Pull Llama model
ollama pull llama3.1:8b

# Start Ollama server
ollama serve  # Runs on http://localhost:11434
```

3. **Backend Setup**
```bash
cd backend
# Edit src/main/resources/application.yml with your database credentials
mvn clean install
mvn spring-boot:run
```

3. **Frontend Setup**
```bash
cd frontend
npm install
cp .env.example .env
# Edit .env with your backend API URL
npm run dev
```

4. **Access the application**
- Frontend: http://localhost:5173
- Backend API: http://localhost:3001

---

## 📚 Documentation

| Document | Description |
|----------|-------------|
| [REQUIREMENTS.md](./REQUIREMENTS.md) | Complete product requirements (1000+ lines) |
| [QUICK_START_GUIDE.md](./QUICK_START_GUIDE.md) | Step-by-step implementation guide |
| [PROJECT_SUMMARY.md](./PROJECT_SUMMARY.md) | Executive summary and overview |

---

## 🎨 Screenshots

_Coming soon after implementation..._

---

## 🧪 Testing

### Backend Tests
```bash
cd backend
npm test
```

### Frontend Tests
```bash
cd frontend
npm test
```

### Manual Testing
- Use Postman collection (coming soon)
- Test AI chatbot with sample conversations
- Verify all CRUD operations

---

## 🚢 Deployment

### Recommended Platforms
- **Frontend:** Vercel (automatic deployment)
- **Backend:** Railway or Render (free tier)
- **Database:** Supabase (managed PostgreSQL)

### Deployment Steps
See [QUICK_START_GUIDE.md](./QUICK_START_GUIDE.md#deployment-quick-steps) for detailed instructions.

---

## 🤝 Contributing

This is an intern project, but suggestions and improvements are welcome!

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is created for educational purposes as part of the Tekion internship program.

---

## 👨‍💻 Author

**Intern Developer**  
Tekion Internship Program 2026

---

## 🙏 Acknowledgments

- Tekion for the internship opportunity
- OpenAI/Anthropic for AI capabilities
- The open-source community for amazing tools

---

## 📞 Support

For questions or issues:
1. Check the [REQUIREMENTS.md](./REQUIREMENTS.md) for detailed specifications
2. Review [QUICK_START_GUIDE.md](./QUICK_START_GUIDE.md) for implementation help
3. Open an issue in the repository

---

**Built with ❤️ for Tekion**

