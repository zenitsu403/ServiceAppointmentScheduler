# 🎯 Implementation Plan - AI Service Appointment Scheduler

**Project Duration:** 2 Days (16 hours)  
**Tech Stack:** Spring Boot + React + PostgreSQL + Llama (Ollama)  
**Approach:** Agile, iterative development with continuous testing

---

## 📋 Executive Summary

This plan breaks down the 2-day implementation into **8 major phases** with **40+ granular tasks**. Each task includes:
- ⏱️ **Time estimate**
- 🎯 **Success criteria**
- 🔗 **Dependencies**
- ✅ **Verification steps**

---

## 🗓️ High-Level Timeline

```
DAY 1 (8 hours)
├── Phase 1: Environment Setup (1 hour)
├── Phase 2: Database & Entities (1.5 hours)
├── Phase 3: Authentication System (2 hours)
├── Phase 4: Core APIs (2 hours)
└── Phase 5: AI Integration (1.5 hours)

DAY 2 (8 hours)
├── Phase 6: Frontend Foundation (2 hours)
├── Phase 7: UI Components (4 hours)
├── Phase 8: Integration & Testing (2 hours)
```

---

## 📊 Task Priority Matrix

### P0 (Must Have - Core Functionality)
- ✅ Authentication (login/register)
- ✅ Appointment CRUD operations
- ✅ Customer management
- ✅ AI chatbot for booking
- ✅ Calendar view

### P1 (Should Have - Enhanced UX)
- 🔶 Vehicle management
- 🔶 Dashboard analytics
- 🔶 Search and filters
- 🔶 Form validation

### P2 (Nice to Have - Polish)
- 🔷 Advanced error handling
- 🔷 Loading states
- 🔷 Toast notifications
- 🔷 Responsive design refinements

---

## 🚀 DAY 1: Backend Development

---

### **PHASE 1: Environment Setup** ⏱️ 1 hour

#### Task 1.1: Install Prerequisites (15 min)
**Objective:** Set up development environment

**Steps:**
1. Verify Java 17+ installation
   ```bash
   java -version  # Should show 17 or higher
   ```
2. Verify Maven installation
   ```bash
   mvn -version
   ```
3. Install Ollama
   ```bash
   # macOS/Linux
   curl -fsSL https://ollama.com/install.sh | sh
   
   # Windows: Download from https://ollama.com/download
   ```
4. Pull Llama model (this takes 5-10 minutes)
   ```bash
   ollama pull llama3.1:8b
   ```

**Success Criteria:**
- ✅ Java 17+ running
- ✅ Maven working
- ✅ Ollama installed and model downloaded

**Verification:**
```bash
ollama list  # Should show llama3.1:8b
```

---

#### Task 1.2: Create Supabase Database (15 min)
**Objective:** Set up PostgreSQL database

**Steps:**
1. Go to https://supabase.com
2. Create new project
3. Wait for database provisioning (2-3 minutes)
4. Copy connection string from Settings > Database
5. Note down: Host, Database name, Port, User, Password

**Success Criteria:**
- ✅ Supabase project created
- ✅ Connection credentials saved

**Verification:**
Test connection using any PostgreSQL client or command line

---

#### Task 1.3: Generate Spring Boot Project (15 min)
**Objective:** Create backend project structure

**Steps:**
1. Visit https://start.spring.io/
2. Configure:
   - Project: **Maven**
   - Language: **Java**
   - Spring Boot: **3.2.2** (or latest 3.x)
   - Java: **17**
   - Group: `com.tekion`
   - Artifact: `scheduler`
   - Package name: `com.tekion.scheduler`
3. Add dependencies:
   - Spring Web
   - Spring Data JPA
   - Spring Security
   - PostgreSQL Driver
   - Validation
   - Lombok
4. Generate and download
5. Extract to `backend/` folder
6. Open in IDE (IntelliJ IDEA or VS Code)

**Success Criteria:**
- ✅ Project structure created
- ✅ Opens in IDE without errors

**Verification:**
```bash
cd backend
mvn clean install  # Should build successfully
```

---

#### Task 1.4: Configure Application Properties (15 min)
**Objective:** Set up database connection and basic config

**Steps:**
1. Delete `application.properties`
2. Create `src/main/resources/application.yml`
3. Add configuration (see below)
4. Create `application-dev.yml` for local development

**File: application.yml**
```yaml
spring:
  application:
    name: tekion-scheduler
  
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:postgres}
    username: ${DB_USER:postgres}
    password: ${DB_PASSWORD:password}
    driver-class-name: org.postgresql.Driver
  
  jpa:
    hibernate:
      ddl-auto: update  # Change to 'validate' in production
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.PostgreSQLDialect

jwt:
  secret: ${JWT_SECRET:your-256-bit-secret-key-change-in-production-min-32-chars}
  expiration: 86400000  # 24 hours

ollama:
  url: ${OLLAMA_URL:http://localhost:11434/api/generate}
  model: ${OLLAMA_MODEL:llama3.1:8b}
  temperature: 0.7
  max-tokens: 500

server:
  port: 8080
```

**Success Criteria:**
- ✅ Configuration file created
- ✅ Environment variables documented

**Verification:**
```bash
mvn spring-boot:run  # Should start without errors (will fail to connect to DB if not configured)
```

---

### **PHASE 2: Database & Entities** ⏱️ 1.5 hours

#### Task 2.1: Create Entity Classes (30 min)
**Objective:** Define JPA entities for database tables

**Dependencies:** Task 1.3 completed

**Steps:**
1. Create package `com.tekion.scheduler.entity`
2. Create `User.java`
3. Create `Customer.java`
4. Create `Vehicle.java`
5. Create `Appointment.java`
6. Create enums: `UserRole`, `ServiceType`, `AppointmentStatus`

**File: entity/User.java**
```java
package com.tekion.scheduler.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private String firstName;
    private String lastName;

    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.SERVICE_ADVISOR;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

**File: entity/UserRole.java**
```java
package com.tekion.scheduler.entity;

public enum UserRole {
    ADMIN,
    SERVICE_ADVISOR,
    CUSTOMER
}
```

**File: entity/Customer.java**
```java
package com.tekion.scheduler.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String firstName;
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    private String phone;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Vehicle> vehicles = new ArrayList<>();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments = new ArrayList<>();

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

**File: entity/Vehicle.java**
```java
package com.tekion.scheduler.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private Integer year;
    private String make;
    private String model;

    @Column(unique = true)
    private String vin;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments = new ArrayList<>();

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

**File: entity/Appointment.java**
```java
package com.tekion.scheduler.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "appointments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    private LocalDate appointmentDate;
    private LocalTime appointmentTime;

    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;

    private String serviceDescription;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    private Integer estimatedDuration = 60; // minutes

    @Column(length = 1000)
    private String notes;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

**File: entity/ServiceType.java**
```java
package com.tekion.scheduler.entity;

public enum ServiceType {
    OIL_CHANGE,
    TIRE_ROTATION,
    BRAKE_SERVICE,
    ENGINE_DIAGNOSTIC,
    TRANSMISSION_SERVICE,
    GENERAL_INSPECTION
}
```

**File: entity/AppointmentStatus.java**
```java
package com.tekion.scheduler.entity;

public enum AppointmentStatus {
    SCHEDULED,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
```

**Success Criteria:**
- ✅ All 4 entity classes created
- ✅ All 3 enums created
- ✅ Proper JPA annotations
- ✅ Relationships defined

**Verification:**
```bash
mvn clean compile  # Should compile without errors
```

---

#### Task 2.2: Enable JPA Auditing (10 min)
**Objective:** Enable automatic timestamp management

**Steps:**
1. Create `config/JpaConfig.java`
2. Add `@EnableJpaAuditing` annotation

**File: config/JpaConfig.java**
```java
package com.tekion.scheduler.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
```

**Success Criteria:**
- ✅ JPA auditing enabled
- ✅ CreatedDate and LastModifiedDate will auto-populate

---

#### Task 2.3: Create Repository Interfaces (20 min)
**Objective:** Create data access layer

**Steps:**
1. Create package `com.tekion.scheduler.repository`
2. Create repository interfaces for each entity

**File: repository/UserRepository.java**
```java
package com.tekion.scheduler.repository;

import com.tekion.scheduler.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

**File: repository/CustomerRepository.java**
```java
package com.tekion.scheduler.repository;

import com.tekion.scheduler.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    Optional<Customer> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

**File: repository/VehicleRepository.java**
```java
package com.tekion.scheduler.repository;

import com.tekion.scheduler.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
    List<Vehicle> findByCustomerId(UUID customerId);
    Optional<Vehicle> findByVin(String vin);
}
```

**File: repository/AppointmentRepository.java**
```java
package com.tekion.scheduler.repository;

import com.tekion.scheduler.entity.Appointment;
import com.tekion.scheduler.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findByCustomerId(UUID customerId);
    List<Appointment> findByAppointmentDate(LocalDate date);
    List<Appointment> findByStatus(AppointmentStatus status);
    List<Appointment> findByAppointmentDateBetween(LocalDate start, LocalDate end);
}
```

**Success Criteria:**
- ✅ All 4 repositories created
- ✅ Custom query methods defined

---

#### Task 2.4: Test Database Connection (10 min)
**Objective:** Verify entities create tables in database

**Steps:**
1. Update `application.yml` with Supabase credentials
2. Run the application
3. Check Supabase dashboard for tables

**Verification:**
```bash
mvn spring-boot:run
```

Check logs for:
```
Hibernate: create table users (...)
Hibernate: create table customers (...)
Hibernate: create table vehicles (...)
Hibernate: create table appointments (...)
```

**Success Criteria:**
- ✅ Application starts without errors
- ✅ Tables created in Supabase
- ✅ No SQL errors in logs

---

#### Task 2.5: Create Sample Data Seeder (20 min)
**Objective:** Populate database with test data

**Steps:**
1. Create `config/DataSeeder.java`
2. Implement `CommandLineRunner` to seed data

**File: config/DataSeeder.java**
```java
package com.tekion.scheduler.config;

import com.tekion.scheduler.entity.*;
import com.tekion.scheduler.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initDatabase() {
        return args -> {
            // Only seed if database is empty
            if (userRepository.count() > 0) {
                return;
            }

            // Create admin user
            User admin = new User();
            admin.setEmail("admin@tekion.com");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);

            // Create service advisor
            User advisor = new User();
            advisor.setEmail("advisor@tekion.com");
            advisor.setPasswordHash(passwordEncoder.encode("advisor123"));
            advisor.setFirstName("Service");
            advisor.setLastName("Advisor");
            advisor.setRole(UserRole.SERVICE_ADVISOR);
            userRepository.save(advisor);

            // Create sample customers
            Customer customer1 = new Customer();
            customer1.setFirstName("John");
            customer1.setLastName("Doe");
            customer1.setEmail("john.doe@example.com");
            customer1.setPhone("555-0101");
            customerRepository.save(customer1);

            Customer customer2 = new Customer();
            customer2.setFirstName("Jane");
            customer2.setLastName("Smith");
            customer2.setEmail("jane.smith@example.com");
            customer2.setPhone("555-0102");
            customerRepository.save(customer2);

            // Create sample vehicles
            Vehicle vehicle1 = new Vehicle();
            vehicle1.setCustomer(customer1);
            vehicle1.setYear(2020);
            vehicle1.setMake("Honda");
            vehicle1.setModel("Accord");
            vehicle1.setVin("1HGCV1F30LA000001");
            vehicleRepository.save(vehicle1);

            Vehicle vehicle2 = new Vehicle();
            vehicle2.setCustomer(customer2);
            vehicle2.setYear(2021);
            vehicle2.setMake("Toyota");
            vehicle2.setModel("Camry");
            vehicle2.setVin("4T1B11HK5MU000001");
            vehicleRepository.save(vehicle2);

            // Create sample appointments
            Appointment apt1 = new Appointment();
            apt1.setCustomer(customer1);
            apt1.setVehicle(vehicle1);
            apt1.setAppointmentDate(LocalDate.now().plusDays(1));
            apt1.setAppointmentTime(LocalTime.of(10, 0));
            apt1.setServiceType(ServiceType.OIL_CHANGE);
            apt1.setServiceDescription("Regular oil change");
            apt1.setStatus(AppointmentStatus.SCHEDULED);
            apt1.setEstimatedDuration(60);
            appointmentRepository.save(apt1);

            Appointment apt2 = new Appointment();
            apt2.setCustomer(customer2);
            apt2.setVehicle(vehicle2);
            apt2.setAppointmentDate(LocalDate.now().plusDays(2));
            apt2.setAppointmentTime(LocalTime.of(14, 0));
            apt2.setServiceType(ServiceType.BRAKE_SERVICE);
            apt2.setServiceDescription("Brake inspection and service");
            apt2.setStatus(AppointmentStatus.SCHEDULED);
            apt2.setEstimatedDuration(90);
            appointmentRepository.save(apt2);

            System.out.println("✅ Database seeded with sample data!");
        };
    }
}
```

**Success Criteria:**
- ✅ Seeder created
- ✅ Sample data inserted on first run
- ✅ Idempotent (doesn't duplicate data)

**Verification:**
```bash
mvn spring-boot:run
```
Check Supabase dashboard - should see 2 users, 2 customers, 2 vehicles, 2 appointments

---

### **PHASE 3: Authentication System** ⏱️ 2 hours

#### Task 3.1: Add Security Dependencies (5 min)
**Objective:** Ensure Spring Security and JWT dependencies are present

**Steps:**
1. Open `pom.xml`
2. Verify dependencies exist (should be there from Spring Initializr)
3. Add JWT dependency

**Add to pom.xml:**
```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
```

**Success Criteria:**
- ✅ Dependencies added
- ✅ Maven resolves dependencies

**Verification:**
```bash
mvn clean install
```

---

#### Task 3.2: Create JWT Utility Class (30 min)
**Objective:** Implement JWT token generation and validation

**Steps:**
1. Create package `com.tekion.scheduler.security`
2. Create `JwtUtil.java`

**File: security/JwtUtil.java**
```java
package com.tekion.scheduler.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername());
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
```

**Success Criteria:**
- ✅ JWT utility class created
- ✅ Token generation method implemented
- ✅ Token validation method implemented

---

#### Task 3.3: Create UserDetailsService Implementation (20 min)
**Objective:** Load user from database for authentication

**File: security/CustomUserDetailsService.java**
```java
package com.tekion.scheduler.security;

import com.tekion.scheduler.entity.User;
import com.tekion.scheduler.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}
```

**Success Criteria:**
- ✅ UserDetailsService implemented
- ✅ Loads user from database

---

#### Task 3.4: Create JWT Authentication Filter (30 min)
**Objective:** Intercept requests and validate JWT tokens

**File: security/JwtAuthenticationFilter.java**
```java
package com.tekion.scheduler.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(jwt);
            } catch (Exception e) {
                logger.error("JWT token extraction failed", e);
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtUtil.validateToken(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                    );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
```

**Success Criteria:**
- ✅ Filter created
- ✅ Extracts JWT from Authorization header
- ✅ Validates token and sets authentication

---

#### Task 3.5: Create Security Configuration (35 min)
**Objective:** Configure Spring Security with JWT

**File: config/SecurityConfig.java**
```java
package com.tekion.scheduler.config;

import com.tekion.scheduler.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/health").permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**Success Criteria:**
- ✅ Security configuration created
- ✅ CORS enabled for frontend
- ✅ JWT filter integrated
- ✅ Auth endpoints public, others protected

---

#### Task 3.6: Create DTOs for Authentication (20 min)
**Objective:** Create request/response objects

**Steps:**
1. Create package `com.tekion.scheduler.dto`
2. Create DTO classes

**File: dto/LoginRequest.java**
```java
package com.tekion.scheduler.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
```

**File: dto/RegisterRequest.java**
```java
package com.tekion.scheduler.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;
}
```

**File: dto/AuthResponse.java**
```java
package com.tekion.scheduler.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
}
```

**Success Criteria:**
- ✅ All DTOs created
- ✅ Validation annotations added

---

#### Task 3.7: Create Auth Service & Controller (40 min)
**Objective:** Implement authentication endpoints

**File: service/AuthService.java**
```java
package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.AuthResponse;
import com.tekion.scheduler.dto.LoginRequest;
import com.tekion.scheduler.dto.RegisterRequest;
import com.tekion.scheduler.entity.User;
import com.tekion.scheduler.entity.UserRole;
import com.tekion.scheduler.repository.UserRepository;
import com.tekion.scheduler.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public AuthResponse register(RegisterRequest request) {
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Create new user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole(UserRole.SERVICE_ADVISOR);

        userRepository.save(user);

        // Generate token
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(
            token,
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getRole().name()
        );
    }

    public AuthResponse login(LoginRequest request) {
        // Authenticate user
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
            )
        );

        // Load user details
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate token
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(
            token,
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getRole().name()
        );
    }
}
```

**File: controller/AuthController.java**
```java
package com.tekion.scheduler.controller;

import com.tekion.scheduler.dto.AuthResponse;
import com.tekion.scheduler.dto.LoginRequest;
import com.tekion.scheduler.dto.RegisterRequest;
import com.tekion.scheduler.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
```

**Success Criteria:**
- ✅ Auth service created
- ✅ Auth controller created
- ✅ Register endpoint working
- ✅ Login endpoint working

**Verification:**
```bash
# Start application
mvn spring-boot:run

# Test in another terminal
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123","firstName":"Test","lastName":"User"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123"}'
```

---

### **PHASE 4: Core APIs** ⏱️ 2 hours

#### Task 4.1: Create Global Exception Handler (15 min)
**Objective:** Centralized error handling

**File: exception/GlobalExceptionHandler.java**
```java
package com.tekion.scheduler.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("errors", errors);

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(BadCredentialsException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.UNAUTHORIZED.value());
        response.put("message", "Invalid email or password");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("message", ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("message", "An error occurred");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
```

**Success Criteria:**
- ✅ Exception handler created
- ✅ Handles validation errors
- ✅ Handles authentication errors

---

#### Task 4.2: Create Customer DTOs & Service (30 min)
**Objective:** Implement customer management

**File: dto/CustomerDTO.java**
```java
package com.tekion.scheduler.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CustomerDTO {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**File: dto/CreateCustomerRequest.java**
```java
package com.tekion.scheduler.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateCustomerRequest {
    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\d{3}-\\d{3}-\\d{4}$", message = "Phone must be in format XXX-XXX-XXXX")
    private String phone;
}
```

**File: service/CustomerService.java**
```java
package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.CreateCustomerRequest;
import com.tekion.scheduler.dto.CustomerDTO;
import com.tekion.scheduler.entity.Customer;
import com.tekion.scheduler.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public CustomerDTO getCustomerById(UUID id) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        return convertToDTO(customer);
    }

    public CustomerDTO createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());

        Customer saved = customerRepository.save(customer);
        return convertToDTO(saved);
    }

    public CustomerDTO updateCustomer(UUID id, CreateCustomerRequest request) {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found"));

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());

        Customer updated = customerRepository.save(customer);
        return convertToDTO(updated);
    }

    public void deleteCustomer(UUID id) {
        if (!customerRepository.existsById(id)) {
            throw new RuntimeException("Customer not found");
        }
        customerRepository.deleteById(id);
    }

    private CustomerDTO convertToDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setFirstName(customer.getFirstName());
        dto.setLastName(customer.getLastName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setCreatedAt(customer.getCreatedAt());
        dto.setUpdatedAt(customer.getUpdatedAt());
        return dto;
    }
}
```

**File: controller/CustomerController.java**
```java
package com.tekion.scheduler.controller;

import com.tekion.scheduler.dto.CreateCustomerRequest;
import com.tekion.scheduler.dto.CustomerDTO;
import com.tekion.scheduler.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getCustomerById(@PathVariable UUID id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @PostMapping
    public ResponseEntity<CustomerDTO> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        return ResponseEntity.ok(customerService.createCustomer(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateCustomer(
            @PathVariable UUID id,
            @Valid @RequestBody CreateCustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
```

**Success Criteria:**
- ✅ Customer CRUD endpoints working
- ✅ Validation working
- ✅ Error handling working

**Verification:**
Test with Postman or curl

---

#### Task 4.3: Create Appointment DTOs & Service (45 min)
**Objective:** Implement appointment management (P0 feature)

**File: dto/AppointmentDTO.java**
```java
package com.tekion.scheduler.dto;

import com.tekion.scheduler.entity.AppointmentStatus;
import com.tekion.scheduler.entity.ServiceType;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class AppointmentDTO {
    private UUID id;
    private UUID customerId;
    private String customerName;
    private UUID vehicleId;
    private String vehicleInfo;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private ServiceType serviceType;
    private String serviceDescription;
    private AppointmentStatus status;
    private Integer estimatedDuration;
    private String notes;
    private LocalDateTime createdAt;
}
```

**File: dto/CreateAppointmentRequest.java**
```java
package com.tekion.scheduler.dto;

import com.tekion.scheduler.entity.ServiceType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class CreateAppointmentRequest {
    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Vehicle ID is required")
    private UUID vehicleId;

    @NotNull(message = "Appointment date is required")
    @Future(message = "Appointment date must be in the future")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required")
    private LocalTime appointmentTime;

    @NotNull(message = "Service type is required")
    private ServiceType serviceType;

    private String serviceDescription;
    private String notes;
}
```

**File: service/AppointmentService.java**
```java
package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.AppointmentDTO;
import com.tekion.scheduler.dto.CreateAppointmentRequest;
import com.tekion.scheduler.entity.Appointment;
import com.tekion.scheduler.entity.AppointmentStatus;
import com.tekion.scheduler.entity.Customer;
import com.tekion.scheduler.entity.Vehicle;
import com.tekion.scheduler.repository.AppointmentRepository;
import com.tekion.scheduler.repository.CustomerRepository;
import com.tekion.scheduler.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;

    public List<AppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public List<AppointmentDTO> getAppointmentsByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    public AppointmentDTO getAppointmentById(UUID id) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appointment not found"));
        return convertToDTO(appointment);
    }

    public AppointmentDTO createAppointment(CreateAppointmentRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new RuntimeException("Customer not found"));

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
            .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setVehicle(vehicle);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setServiceType(request.getServiceType());
        appointment.setServiceDescription(request.getServiceDescription());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setNotes(request.getNotes());
        appointment.setEstimatedDuration(getEstimatedDuration(request.getServiceType()));

        Appointment saved = appointmentRepository.save(appointment);
        return convertToDTO(saved);
    }

    public AppointmentDTO updateAppointmentStatus(UUID id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Appointment not found"));

        appointment.setStatus(status);
        Appointment updated = appointmentRepository.save(appointment);
        return convertToDTO(updated);
    }

    public void deleteAppointment(UUID id) {
        if (!appointmentRepository.existsById(id)) {
            throw new RuntimeException("Appointment not found");
        }
        appointmentRepository.deleteById(id);
    }

    private Integer getEstimatedDuration(com.tekion.scheduler.entity.ServiceType serviceType) {
        return switch (serviceType) {
            case OIL_CHANGE -> 60;
            case TIRE_ROTATION -> 45;
            case BRAKE_SERVICE -> 90;
            case ENGINE_DIAGNOSTIC -> 60;
            case TRANSMISSION_SERVICE -> 120;
            case GENERAL_INSPECTION -> 30;
        };
    }

    private AppointmentDTO convertToDTO(Appointment appointment) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setId(appointment.getId());
        dto.setCustomerId(appointment.getCustomer().getId());
        dto.setCustomerName(appointment.getCustomer().getFirstName() + " " + appointment.getCustomer().getLastName());
        dto.setVehicleId(appointment.getVehicle().getId());
        dto.setVehicleInfo(appointment.getVehicle().getYear() + " " +
                          appointment.getVehicle().getMake() + " " +
                          appointment.getVehicle().getModel());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setAppointmentTime(appointment.getAppointmentTime());
        dto.setServiceType(appointment.getServiceType());
        dto.setServiceDescription(appointment.getServiceDescription());
        dto.setStatus(appointment.getStatus());
        dto.setEstimatedDuration(appointment.getEstimatedDuration());
        dto.setNotes(appointment.getNotes());
        dto.setCreatedAt(appointment.getCreatedAt());
        return dto;
    }
}
```

**File: controller/AppointmentController.java**
```java
package com.tekion.scheduler.controller;

import com.tekion.scheduler.dto.AppointmentDTO;
import com.tekion.scheduler.dto.CreateAppointmentRequest;
import com.tekion.scheduler.entity.AppointmentStatus;
import com.tekion.scheduler.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    public ResponseEntity<List<AppointmentDTO>> getAllAppointments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date != null) {
            return ResponseEntity.ok(appointmentService.getAppointmentsByDate(date));
        }
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentDTO> getAppointmentById(@PathVariable UUID id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    @PostMapping
    public ResponseEntity<AppointmentDTO> createAppointment(@Valid @RequestBody CreateAppointmentRequest request) {
        return ResponseEntity.ok(appointmentService.createAppointment(request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AppointmentDTO> updateStatus(
            @PathVariable UUID id,
            @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(appointmentService.updateAppointmentStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable UUID id) {
        appointmentService.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }
}
```

**Success Criteria:**
- ✅ Appointment CRUD working
- ✅ Date filtering working
- ✅ Status updates working

---

#### Task 4.4: Test All APIs (30 min)
**Objective:** Verify all endpoints work correctly

**Verification Checklist:**
- [ ] POST /api/auth/register - Create new user
- [ ] POST /api/auth/login - Get JWT token
- [ ] GET /api/customers - List customers (with token)
- [ ] POST /api/customers - Create customer
- [ ] GET /api/appointments - List appointments
- [ ] POST /api/appointments - Create appointment
- [ ] PATCH /api/appointments/{id}/status - Update status

Use Postman collection or curl scripts

---

### **PHASE 5: AI Integration (Llama via Ollama)** ⏱️ 1.5 hours

#### Task 5.1: Start Ollama Server (5 min)
**Objective:** Ensure Ollama is running

**Steps:**
```bash
# In a separate terminal
ollama serve

# Verify it's running
curl http://localhost:11434/api/generate -d '{
  "model": "llama3.1:8b",
  "prompt": "Hello",
  "stream": false
}'
```

**Success Criteria:**
- ✅ Ollama server running on port 11434
- ✅ Test request returns response

---

#### Task 5.2: Create Ollama Configuration (10 min)
**Objective:** Configure Ollama connection

**File: config/OllamaConfig.java**
```java
package com.tekion.scheduler.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class OllamaConfig {

    @Value("${ollama.url}")
    private String ollamaUrl;

    @Value("${ollama.model}")
    private String model;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    public String getOllamaUrl() {
        return ollamaUrl;
    }

    public String getModel() {
        return model;
    }
}
```

**Success Criteria:**
- ✅ Configuration class created
- ✅ RestTemplate bean configured

---

#### Task 5.3: Create Chat DTOs (15 min)
**Objective:** Define chat request/response structures

**File: dto/ChatMessage.java**
```java
package com.tekion.scheduler.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessage {
    private String role; // "user" or "assistant"
    private String content;
}
```

**File: dto/ChatRequest.java**
```java
package com.tekion.scheduler.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ChatRequest {
    @NotBlank(message = "Message is required")
    private String message;

    private List<ChatMessage> history = new ArrayList<>();
}
```

**File: dto/ChatResponse.java**
```java
package com.tekion.scheduler.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatResponse {
    private String response;
    private boolean appointmentCreated;
    private String appointmentId;
}
```

**Success Criteria:**
- ✅ Chat DTOs created

---

#### Task 5.4: Create Llama Service (40 min)
**Objective:** Implement AI chatbot logic

**File: service/LlamaService.java**
```java
package com.tekion.scheduler.service;

import com.tekion.scheduler.config.OllamaConfig;
import com.tekion.scheduler.dto.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LlamaService {

    private final RestTemplate restTemplate;
    private final OllamaConfig ollamaConfig;

    @Value("${ollama.temperature:0.7}")
    private Double temperature;

    @Value("${ollama.max-tokens:500}")
    private Integer maxTokens;

    private static final String SYSTEM_PROMPT = """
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
        5. Always provide appointment confirmation summary

        REQUIRED INFORMATION:
        - Customer: First name, last name, phone, email
        - Vehicle: Year, make, model
        - Service: Type of service needed
        - Timing: Preferred date and time
        """;

    public String generateResponse(String userMessage, List<ChatMessage> history) {
        try {
            // Build conversation context
            String fullPrompt = buildPromptWithHistory(userMessage, history);

            // Create request payload
            Map<String, Object> request = new HashMap<>();
            request.put("model", ollamaConfig.getModel());
            request.put("prompt", fullPrompt);
            request.put("stream", false);

            Map<String, Object> options = new HashMap<>();
            options.put("temperature", temperature);
            options.put("num_predict", maxTokens);
            request.put("options", options);

            // Call Ollama API
            ResponseEntity<Map> response = restTemplate.postForEntity(
                ollamaConfig.getOllamaUrl(),
                request,
                Map.class
            );

            if (response.getBody() != null && response.getBody().containsKey("response")) {
                return (String) response.getBody().get("response");
            }

            return "I'm sorry, I couldn't process that request. Please try again.";

        } catch (Exception e) {
            System.err.println("Error calling Ollama: " + e.getMessage());
            return "I'm experiencing technical difficulties. Please try again later.";
        }
    }

    private String buildPromptWithHistory(String userMessage, List<ChatMessage> history) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("System: ").append(SYSTEM_PROMPT).append("\n\n");

        // Add conversation history
        for (ChatMessage msg : history) {
            if ("user".equals(msg.getRole())) {
                prompt.append("User: ").append(msg.getContent()).append("\n");
            } else {
                prompt.append("Assistant: ").append(msg.getContent()).append("\n");
            }
        }

        // Add current user message
        prompt.append("User: ").append(userMessage).append("\n");
        prompt.append("Assistant: ");

        return prompt.toString();
    }
}
```

**Success Criteria:**
- ✅ Llama service created
- ✅ Ollama API integration working
- ✅ Conversation context maintained

---

#### Task 5.5: Create Chat Controller (20 min)
**Objective:** Expose chat endpoint

**File: controller/ChatController.java**
```java
package com.tekion.scheduler.controller;

import com.tekion.scheduler.dto.ChatRequest;
import com.tekion.scheduler.dto.ChatResponse;
import com.tekion.scheduler.service.LlamaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final LlamaService llamaService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String response = llamaService.generateResponse(request.getMessage(), request.getHistory());

        // For now, we're not auto-creating appointments
        // This can be enhanced in Phase 2 with entity extraction
        return ResponseEntity.ok(new ChatResponse(response, false, null));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Chat service is running");
    }
}
```

**Success Criteria:**
- ✅ Chat endpoint working
- ✅ Returns AI-generated responses

**Verification:**
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "message": "I need an oil change for my 2020 Honda Accord",
    "history": []
  }'
```

---

#### Task 5.6: Test AI Chatbot (20 min)
**Objective:** Verify chatbot responds correctly

**Test Scenarios:**
1. "Hello" - Should greet and offer help
2. "I need an oil change" - Should ask for details
3. "My car is a 2020 Honda Accord" - Should acknowledge
4. "I want to book for tomorrow at 10 AM" - Should confirm

**Success Criteria:**
- ✅ Chatbot responds naturally
- ✅ Maintains conversation context
- ✅ Asks relevant follow-up questions

---

## 🎉 **END OF DAY 1**

**Deliverables Checklist:**
- ✅ Spring Boot backend running
- ✅ PostgreSQL database with tables
- ✅ JWT authentication working
- ✅ Customer CRUD API
- ✅ Appointment CRUD API
- ✅ AI chatbot responding via Ollama
- ✅ All endpoints tested

**Tomorrow:** Frontend development with React!

---

## 🚀 DAY 2: Frontend Development

---

### **PHASE 6: Frontend Foundation** ⏱️ 2 hours

#### Task 6.1: Create React Project (15 min)
**Objective:** Set up React + Vite project

**Steps:**
```bash
# From project root
npm create vite@latest frontend -- --template react
cd frontend
npm install
```

**Install dependencies:**
```bash
npm install react-router-dom axios
npm install -D tailwindcss postcss autoprefixer
npx tailwindcss init -p
```

**Success Criteria:**
- ✅ React project created
- ✅ Dependencies installed
- ✅ Dev server runs (`npm run dev`)

---

#### Task 6.2: Configure Tailwind CSS (15 min)
**Objective:** Set up styling framework

**File: tailwind.config.js**
```javascript
/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {},
  },
  plugins: [],
}
```

**File: src/index.css**
```css
@tailwind base;
@tailwind components;
@tailwind utilities;
```

**Success Criteria:**
- ✅ Tailwind configured
- ✅ Styles working

---

#### Task 6.3: Create Project Structure (15 min)
**Objective:** Organize frontend code

**Steps:**
```bash
cd src
mkdir components pages services context utils
mkdir components/auth components/appointments components/customers components/chat components/common
```

**Structure:**
```
src/
├── components/
│   ├── auth/
│   ├── appointments/
│   ├── customers/
│   ├── chat/
│   └── common/
├── pages/
├── services/
├── context/
├── utils/
├── App.jsx
└── main.jsx
```

**Success Criteria:**
- ✅ Folder structure created

---

#### Task 6.4: Create API Service (30 min)
**Objective:** Set up Axios client for API calls

**File: services/api.js**
```javascript
import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
```

**File: services/authService.js**
```javascript
import api from './api';

export const authService = {
  login: async (email, password) => {
    const response = await api.post('/auth/login', { email, password });
    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('user', JSON.stringify(response.data));
    }
    return response.data;
  },

  register: async (userData) => {
    const response = await api.post('/auth/register', userData);
    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('user', JSON.stringify(response.data));
    }
    return response.data;
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },

  getCurrentUser: () => {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
  },
};
```

**File: services/appointmentService.js**
```javascript
import api from './api';

export const appointmentService = {
  getAll: () => api.get('/appointments'),
  getById: (id) => api.get(`/appointments/${id}`),
  getByDate: (date) => api.get(`/appointments?date=${date}`),
  create: (data) => api.post('/appointments', data),
  updateStatus: (id, status) => api.patch(`/appointments/${id}/status?status=${status}`),
  delete: (id) => api.delete(`/appointments/${id}`),
};
```

**File: services/customerService.js**
```javascript
import api from './api';

export const customerService = {
  getAll: () => api.get('/customers'),
  getById: (id) => api.get(`/customers/${id}`),
  create: (data) => api.post('/customers', data),
  update: (id, data) => api.put(`/customers/${id}`, data),
  delete: (id) => api.delete(`/customers/${id}`),
};
```

**File: services/chatService.js**
```javascript
import api from './api';

export const chatService = {
  sendMessage: (message, history = []) =>
    api.post('/chat', { message, history }),
};
```

**Success Criteria:**
- ✅ API services created
- ✅ JWT token handling working
- ✅ Error handling configured

---

#### Task 6.5: Create Auth Context (30 min)
**Objective:** Manage authentication state

**File: context/AuthContext.jsx**
```javascript
import { createContext, useState, useContext, useEffect } from 'react';
import { authService } from '../services/authService';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const currentUser = authService.getCurrentUser();
    setUser(currentUser);
    setLoading(false);
  }, []);

  const login = async (email, password) => {
    const userData = await authService.login(email, password);
    setUser(userData);
    return userData;
  };

  const register = async (userData) => {
    const newUser = await authService.register(userData);
    setUser(newUser);
    return newUser;
  };

  const logout = () => {
    authService.logout();
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout, loading }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
};
```

**Success Criteria:**
- ✅ Auth context created
- ✅ Login/logout functions working

---

#### Task 6.6: Create Router Setup (15 min)
**Objective:** Set up React Router

**File: App.jsx**
```javascript
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import AppointmentsPage from './pages/AppointmentsPage';
import CustomersPage from './pages/CustomersPage';
import ChatPage from './pages/ChatPage';

const PrivateRoute = ({ children }) => {
  const { user, loading } = useAuth();

  if (loading) return <div>Loading...</div>;
  return user ? children : <Navigate to="/login" />;
};

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/" element={<PrivateRoute><DashboardPage /></PrivateRoute>} />
          <Route path="/appointments" element={<PrivateRoute><AppointmentsPage /></PrivateRoute>} />
          <Route path="/customers" element={<PrivateRoute><CustomersPage /></PrivateRoute>} />
          <Route path="/chat" element={<PrivateRoute><ChatPage /></PrivateRoute>} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
```

**Success Criteria:**
- ✅ Router configured
- ✅ Protected routes working

---

### **PHASE 7: UI Components** ⏱️ 4 hours

#### Task 7.1: Create Login Page (30 min)
**Objective:** Build authentication UI

**File: pages/LoginPage.jsx**
```javascript
import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await login(email, password);
      navigate('/');
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100">
      <div className="max-w-md w-full bg-white rounded-lg shadow-md p-8">
        <h2 className="text-3xl font-bold text-center mb-6">Login</h2>

        {error && (
          <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="mb-4">
            <label className="block text-gray-700 mb-2">Email</label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              required
            />
          </div>

          <div className="mb-6">
            <label className="block text-gray-700 mb-2">Password</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              required
            />
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 disabled:bg-gray-400"
          >
            {loading ? 'Logging in...' : 'Login'}
          </button>
        </form>

        <p className="text-center mt-4 text-gray-600">
          Don't have an account?{' '}
          <Link to="/register" className="text-blue-600 hover:underline">
            Register
          </Link>
        </p>
      </div>
    </div>
  );
}
```

**Success Criteria:**
- ✅ Login form working
- ✅ Error handling
- ✅ Redirects after login

---

#### Task 7.2: Create Dashboard Page (45 min)
**Objective:** Build main dashboard with stats

**File: pages/DashboardPage.jsx**
```javascript
import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { appointmentService } from '../services/appointmentService';
import Navbar from '../components/common/Navbar';

export default function DashboardPage() {
  const [stats, setStats] = useState({
    today: 0,
    thisWeek: 0,
    thisMonth: 0,
  });
  const [recentAppointments, setRecentAppointments] = useState([]);
  const { user } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      const response = await appointmentService.getAll();
      const appointments = response.data;

      const today = new Date().toISOString().split('T')[0];
      const todayCount = appointments.filter(apt => apt.appointmentDate === today).length;

      setStats({
        today: todayCount,
        thisWeek: appointments.length,
        thisMonth: appointments.length,
      });

      setRecentAppointments(appointments.slice(0, 5));
    } catch (error) {
      console.error('Failed to load dashboard data', error);
    }
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <Navbar />

      <div className="max-w-7xl mx-auto px-4 py-8">
        <h1 className="text-3xl font-bold mb-8">
          Welcome, {user?.firstName}!
        </h1>

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-gray-500 text-sm font-medium">Today's Appointments</h3>
            <p className="text-3xl font-bold text-blue-600 mt-2">{stats.today}</p>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-gray-500 text-sm font-medium">This Week</h3>
            <p className="text-3xl font-bold text-green-600 mt-2">{stats.thisWeek}</p>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-gray-500 text-sm font-medium">This Month</h3>
            <p className="text-3xl font-bold text-purple-600 mt-2">{stats.thisMonth}</p>
          </div>
        </div>

        {/* Quick Actions */}
        <div className="bg-white rounded-lg shadow p-6 mb-8">
          <h2 className="text-xl font-bold mb-4">Quick Actions</h2>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            <button
              onClick={() => navigate('/appointments')}
              className="bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700"
            >
              View Appointments
            </button>
            <button
              onClick={() => navigate('/customers')}
              className="bg-green-600 text-white py-3 rounded-lg hover:bg-green-700"
            >
              Manage Customers
            </button>
            <button
              onClick={() => navigate('/chat')}
              className="bg-purple-600 text-white py-3 rounded-lg hover:bg-purple-700"
            >
              AI Chatbot
            </button>
            <button
              className="bg-gray-600 text-white py-3 rounded-lg hover:bg-gray-700"
            >
              Reports
            </button>
          </div>
        </div>

        {/* Recent Appointments */}
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-bold mb-4">Recent Appointments</h2>
          <div className="space-y-3">
            {recentAppointments.map((apt) => (
              <div key={apt.id} className="border-l-4 border-blue-500 pl-4 py-2">
                <p className="font-semibold">{apt.customerName}</p>
                <p className="text-sm text-gray-600">
                  {apt.vehicleInfo} - {apt.serviceType}
                </p>
                <p className="text-sm text-gray-500">
                  {apt.appointmentDate} at {apt.appointmentTime}
                </p>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
```

**File: components/common/Navbar.jsx**
```javascript
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();

  return (
    <nav className="bg-blue-600 text-white shadow-lg">
      <div className="max-w-7xl mx-auto px-4">
        <div className="flex justify-between items-center h-16">
          <div className="flex space-x-8">
            <Link to="/" className="font-bold text-xl">Tekion Scheduler</Link>
            <Link to="/appointments" className="hover:text-blue-200">Appointments</Link>
            <Link to="/customers" className="hover:text-blue-200">Customers</Link>
            <Link to="/chat" className="hover:text-blue-200">AI Chat</Link>
          </div>

          <div className="flex items-center space-x-4">
            <span>{user?.email}</span>
            <button
              onClick={logout}
              className="bg-red-500 px-4 py-2 rounded hover:bg-red-600"
            >
              Logout
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
}
```

**Success Criteria:**
- ✅ Dashboard displays stats
- ✅ Quick actions working
- ✅ Navbar navigation working

---

#### Task 7.3: Create Appointments Page (60 min)
**Objective:** Build appointment management UI

**File: pages/AppointmentsPage.jsx**
```javascript
import { useState, useEffect } from 'react';
import { appointmentService } from '../services/appointmentService';
import Navbar from '../components/common/Navbar';
import AppointmentList from '../components/appointments/AppointmentList';
import CreateAppointmentModal from '../components/appointments/CreateAppointmentModal';

export default function AppointmentsPage() {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);

  useEffect(() => {
    loadAppointments();
  }, []);

  const loadAppointments = async () => {
    try {
      const response = await appointmentService.getAll();
      setAppointments(response.data);
    } catch (error) {
      console.error('Failed to load appointments', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCreate = () => {
    setShowCreateModal(false);
    loadAppointments();
  };

  if (loading) return <div>Loading...</div>;

  return (
    <div className="min-h-screen bg-gray-100">
      <Navbar />

      <div className="max-w-7xl mx-auto px-4 py-8">
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-3xl font-bold">Appointments</h1>
          <button
            onClick={() => setShowCreateModal(true)}
            className="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700"
          >
            + New Appointment
          </button>
        </div>

        <AppointmentList
          appointments={appointments}
          onUpdate={loadAppointments}
        />

        {showCreateModal && (
          <CreateAppointmentModal
            onClose={() => setShowCreateModal(false)}
            onCreate={handleCreate}
          />
        )}
      </div>
    </div>
  );
}
```

**File: components/appointments/AppointmentList.jsx**
```javascript
import { appointmentService } from '../../services/appointmentService';

export default function AppointmentList({ appointments, onUpdate }) {
  const handleStatusChange = async (id, status) => {
    try {
      await appointmentService.updateStatus(id, status);
      onUpdate();
    } catch (error) {
      console.error('Failed to update status', error);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this appointment?')) {
      try {
        await appointmentService.delete(id);
        onUpdate();
      } catch (error) {
        console.error('Failed to delete appointment', error);
      }
    }
  };

  return (
    <div className="bg-white rounded-lg shadow overflow-hidden">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Customer</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Vehicle</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Service</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Date & Time</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Actions</th>
          </tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-200">
          {appointments.map((apt) => (
            <tr key={apt.id}>
              <td className="px-6 py-4 whitespace-nowrap">{apt.customerName}</td>
              <td className="px-6 py-4 whitespace-nowrap">{apt.vehicleInfo}</td>
              <td className="px-6 py-4 whitespace-nowrap">{apt.serviceType}</td>
              <td className="px-6 py-4 whitespace-nowrap">
                {apt.appointmentDate} {apt.appointmentTime}
              </td>
              <td className="px-6 py-4 whitespace-nowrap">
                <select
                  value={apt.status}
                  onChange={(e) => handleStatusChange(apt.id, e.target.value)}
                  className="border rounded px-2 py-1"
                >
                  <option value="SCHEDULED">Scheduled</option>
                  <option value="CONFIRMED">Confirmed</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="COMPLETED">Completed</option>
                  <option value="CANCELLED">Cancelled</option>
                </select>
              </td>
              <td className="px-6 py-4 whitespace-nowrap">
                <button
                  onClick={() => handleDelete(apt.id)}
                  className="text-red-600 hover:text-red-800"
                >
                  Delete
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
```

**Success Criteria:**
- ✅ Appointments list displays
- ✅ Status updates working
- ✅ Delete working

---

#### Task 7.4: Create Chat Page (60 min)
**Objective:** Build AI chatbot interface (P0 feature)

**File: pages/ChatPage.jsx**
```javascript
import { useState } from 'react';
import { chatService } from '../services/chatService';
import Navbar from '../components/common/Navbar';

export default function ChatPage() {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSend = async () => {
    if (!input.trim()) return;

    const userMessage = { role: 'user', content: input };
    setMessages(prev => [...prev, userMessage]);
    setInput('');
    setLoading(true);

    try {
      const history = messages.map(msg => ({
        role: msg.role,
        content: msg.content
      }));

      const response = await chatService.sendMessage(input, history);
      const assistantMessage = {
        role: 'assistant',
        content: response.data.response
      };

      setMessages(prev => [...prev, assistantMessage]);
    } catch (error) {
      console.error('Chat error:', error);
      setMessages(prev => [...prev, {
        role: 'assistant',
        content: 'Sorry, I encountered an error. Please try again.'
      }]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-100">
      <Navbar />

      <div className="max-w-4xl mx-auto px-4 py-8">
        <h1 className="text-3xl font-bold mb-6">AI Appointment Assistant</h1>

        <div className="bg-white rounded-lg shadow h-[600px] flex flex-col">
          {/* Messages */}
          <div className="flex-1 overflow-y-auto p-6 space-y-4">
            {messages.length === 0 && (
              <div className="text-center text-gray-500 mt-20">
                <p className="text-lg">👋 Hi! I'm your AI appointment assistant.</p>
                <p className="mt-2">I can help you book service appointments.</p>
                <p className="mt-2">Try saying: "I need an oil change for my 2020 Honda Accord"</p>
              </div>
            )}

            {messages.map((msg, idx) => (
              <div
                key={idx}
                className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}
              >
                <div
                  className={`max-w-[70%] rounded-lg px-4 py-2 ${
                    msg.role === 'user'
                      ? 'bg-blue-600 text-white'
                      : 'bg-gray-200 text-gray-800'
                  }`}
                >
                  {msg.content}
                </div>
              </div>
            ))}

            {loading && (
              <div className="flex justify-start">
                <div className="bg-gray-200 rounded-lg px-4 py-2">
                  <span className="animate-pulse">Thinking...</span>
                </div>
              </div>
            )}
          </div>

          {/* Input */}
          <div className="border-t p-4">
            <div className="flex space-x-2">
              <input
                type="text"
                value={input}
                onChange={(e) => setInput(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && handleSend()}
                placeholder="Type your message..."
                className="flex-1 border rounded-lg px-4 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                disabled={loading}
              />
              <button
                onClick={handleSend}
                disabled={loading || !input.trim()}
                className="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 disabled:bg-gray-400"
              >
                Send
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
```

**Success Criteria:**
- ✅ Chat interface working
- ✅ Messages display correctly
- ✅ AI responses appear
- ✅ Conversation history maintained

---

#### Task 7.5: Create Customers Page (45 min)
**Objective:** Build customer management UI

**File: pages/CustomersPage.jsx**
```javascript
import { useState, useEffect } from 'react';
import { customerService } from '../services/customerService';
import Navbar from '../components/common/Navbar';

export default function CustomersPage() {
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadCustomers();
  }, []);

  const loadCustomers = async () => {
    try {
      const response = await customerService.getAll();
      setCustomers(response.data);
    } catch (error) {
      console.error('Failed to load customers', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div>Loading...</div>;

  return (
    <div className="min-h-screen bg-gray-100">
      <Navbar />

      <div className="max-w-7xl mx-auto px-4 py-8">
        <h1 className="text-3xl font-bold mb-6">Customers</h1>

        <div className="bg-white rounded-lg shadow overflow-hidden">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Name</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Email</th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Phone</th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {customers.map((customer) => (
                <tr key={customer.id}>
                  <td className="px-6 py-4 whitespace-nowrap">
                    {customer.firstName} {customer.lastName}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">{customer.email}</td>
                  <td className="px-6 py-4 whitespace-nowrap">{customer.phone}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
```

**Success Criteria:**
- ✅ Customers list displays
- ✅ Data loads from API

---

### **PHASE 8: Integration & Testing** ⏱️ 2 hours

#### Task 8.1: End-to-End Testing (60 min)
**Objective:** Test complete user flows

**Test Scenarios:**
1. **User Registration & Login**
   - [ ] Register new user
   - [ ] Login with credentials
   - [ ] JWT token stored
   - [ ] Redirects to dashboard

2. **Dashboard**
   - [ ] Stats display correctly
   - [ ] Recent appointments show
   - [ ] Quick actions navigate

3. **Appointments**
   - [ ] List all appointments
   - [ ] Create new appointment
   - [ ] Update status
   - [ ] Delete appointment

4. **AI Chatbot**
   - [ ] Send message
   - [ ] Receive AI response
   - [ ] Conversation history maintained
   - [ ] Natural language understanding

5. **Customers**
   - [ ] List customers
   - [ ] View customer details

**Success Criteria:**
- ✅ All flows working end-to-end
- ✅ No console errors
- ✅ Data persists correctly

---

#### Task 8.2: Bug Fixes & Polish (45 min)
**Objective:** Fix any issues found during testing

**Common Issues to Check:**
- [ ] CORS errors
- [ ] JWT token expiration
- [ ] Form validation
- [ ] Error messages
- [ ] Loading states
- [ ] Responsive design

---

#### Task 8.3: Documentation & Demo Prep (15 min)
**Objective:** Prepare for presentation

**Create:**
1. README with setup instructions
2. Demo script
3. Screenshots
4. Known limitations list

---

## 🎉 **PROJECT COMPLETE!**

---

## 📊 **Final Deliverables Checklist**

### Backend ✅
- [x] Spring Boot application running
- [x] PostgreSQL database with sample data
- [x] JWT authentication
- [x] Customer CRUD API
- [x] Appointment CRUD API
- [x] AI chatbot via Llama/Ollama
- [x] Error handling
- [x] API documentation

### Frontend ✅
- [x] React application with Vite
- [x] Tailwind CSS styling
- [x] Login/Register pages
- [x] Dashboard with stats
- [x] Appointments management
- [x] Customers list
- [x] AI chat interface
- [x] Responsive design

### Features ✅
- [x] User authentication (P0)
- [x] Appointment CRUD (P0)
- [x] AI-powered booking (P0)
- [x] Customer management (P1)
- [x] Dashboard analytics (P1)

---

## 🚀 **Next Steps (Post-2-Day)**

### Phase 2 Enhancements (Optional)
1. **Calendar View** - Visual appointment calendar
2. **Vehicle Management** - Full CRUD for vehicles
3. **Advanced AI** - Entity extraction and auto-booking
4. **Email Notifications** - Appointment confirmations
5. **Reports** - Analytics and insights
6. **Mobile App** - React Native version

---

## 💡 **Tips for Success**

1. **Time Management**
   - Stick to the timeline
   - Don't over-engineer
   - Focus on P0 features first

2. **Testing**
   - Test after each phase
   - Use Postman for API testing
   - Keep browser console open

3. **Debugging**
   - Check backend logs
   - Verify database state
   - Test Ollama separately

4. **Demo Preparation**
   - Have sample data ready
   - Prepare talking points
   - Show AI chatbot capabilities

---

## 📞 **Troubleshooting Guide**

### Common Issues

**Issue: Ollama not responding**
```bash
# Solution: Restart Ollama
ollama serve
```

**Issue: CORS errors**
```java
// Solution: Check SecurityConfig.java CORS settings
configuration.setAllowedOrigins(List.of("http://localhost:5173"));
```

**Issue: JWT token invalid**
```bash
# Solution: Check JWT secret length (min 32 chars)
# Update application.yml
```

**Issue: Database connection failed**
```bash
# Solution: Verify Supabase credentials in application.yml
```

---

## 🎯 **Success Metrics**

- ✅ Application runs without errors
- ✅ All P0 features working
- ✅ AI chatbot responds naturally
- ✅ Data persists correctly
- ✅ Professional UI/UX
- ✅ Demo-ready presentation

---

**Good luck with your implementation! You've got this! 🚀**


