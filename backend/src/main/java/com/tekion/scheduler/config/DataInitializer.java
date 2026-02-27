package com.tekion.scheduler.config;

import com.tekion.scheduler.entity.Appointment;
import com.tekion.scheduler.entity.Customer;
import com.tekion.scheduler.entity.User;
import com.tekion.scheduler.entity.Vehicle;
import com.tekion.scheduler.repository.AppointmentRepository;
import com.tekion.scheduler.repository.CustomerRepository;
import com.tekion.scheduler.repository.UserRepository;
import com.tekion.scheduler.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("Starting database initialization with dummy data...");

        // Create Users
        List<User> users = createUsers();
        log.info("Created {} users", users.size());

        // Create Customers
        List<Customer> customers = createCustomers();
        log.info("Created {} customers", customers.size());

        // Create Vehicles
        List<Vehicle> vehicles = createVehicles(customers);
        log.info("Created {} vehicles", vehicles.size());

        // Create Appointments
        List<Appointment> appointments = createAppointments(customers, vehicles, users);
        log.info("Created {} appointments", appointments.size());

        log.info("Database initialization completed successfully!");
    }

    private List<User> createUsers() {
        List<User> users = new ArrayList<>();

        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setEmail("admin@tekion.com");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setPhone("+1-555-0001");
        admin.setRole(User.UserRole.ADMIN);
        admin.setActive(true);
        users.add(userRepository.save(admin));

        User advisor = new User();
        advisor.setFirstName("John");
        advisor.setLastName("Advisor");
        advisor.setEmail("john.advisor@tekion.com");
        advisor.setPasswordHash(passwordEncoder.encode("advisor123"));
        advisor.setPhone("+1-555-0002");
        advisor.setRole(User.UserRole.SERVICE_ADVISOR);
        advisor.setActive(true);
        users.add(userRepository.save(advisor));

        User technician = new User();
        technician.setFirstName("Mike");
        technician.setLastName("Technician");
        technician.setEmail("mike.tech@tekion.com");
        technician.setPasswordHash(passwordEncoder.encode("tech123"));
        technician.setPhone("+1-555-0003");
        technician.setRole(User.UserRole.TECHNICIAN);
        technician.setActive(true);
        users.add(userRepository.save(technician));

        User manager = new User();
        manager.setFirstName("Sarah");
        manager.setLastName("Manager");
        manager.setEmail("sarah.manager@tekion.com");
        manager.setPasswordHash(passwordEncoder.encode("manager123"));
        manager.setPhone("+1-555-0004");
        manager.setRole(User.UserRole.MANAGER);
        manager.setActive(true);
        users.add(userRepository.save(manager));

        return users;
    }

    private List<Customer> createCustomers() {
        List<Customer> customers = new ArrayList<>();

        Customer c1 = new Customer();
        c1.setFirstName("Robert");
        c1.setLastName("Johnson");
        c1.setEmail("robert.johnson@email.com");
        c1.setPhone("+1-555-1001");
        c1.setAddress("123 Main St, San Francisco, CA 94102");
        customers.add(customerRepository.save(c1));

        Customer c2 = new Customer();
        c2.setFirstName("Emily");
        c2.setLastName("Davis");
        c2.setEmail("emily.davis@email.com");
        c2.setPhone("+1-555-1002");
        c2.setAddress("456 Oak Ave, San Jose, CA 95110");
        customers.add(customerRepository.save(c2));

        Customer c3 = new Customer();
        c3.setFirstName("Michael");
        c3.setLastName("Brown");
        c3.setEmail("michael.brown@email.com");
        c3.setPhone("+1-555-1003");
        c3.setAddress("789 Pine Rd, Palo Alto, CA 94301");
        customers.add(customerRepository.save(c3));

        Customer c4 = new Customer();
        c4.setFirstName("Jessica");
        c4.setLastName("Wilson");
        c4.setEmail("jessica.wilson@email.com");
        c4.setPhone("+1-555-1004");
        c4.setAddress("321 Elm St, Mountain View, CA 94040");
        customers.add(customerRepository.save(c4));

        Customer c5 = new Customer();
        c5.setFirstName("David");
        c5.setLastName("Martinez");
        c5.setEmail("david.martinez@email.com");
        c5.setPhone("+1-555-1005");
        c5.setAddress("654 Maple Dr, Sunnyvale, CA 94086");
        customers.add(customerRepository.save(c5));

        return customers;
    }

    private List<Vehicle> createVehicles(List<Customer> customers) {
        List<Vehicle> vehicles = new ArrayList<>();

        // Customer 1 - Robert Johnson
        Vehicle v1 = new Vehicle();
        v1.setCustomer(customers.get(0));
        v1.setMake("Toyota");
        v1.setModel("Camry");
        v1.setYear(2022);
        v1.setVin("1HGBH41JXMN109186");
        v1.setLicensePlate("ABC1234");
        v1.setColor("Silver");
        v1.setMileage(15000);
        vehicles.add(vehicleRepository.save(v1));

        // Customer 2 - Emily Davis
        Vehicle v2 = new Vehicle();
        v2.setCustomer(customers.get(1));
        v2.setMake("Honda");
        v2.setModel("Accord");
        v2.setYear(2021);
        v2.setVin("2HGFC2F59MH123456");
        v2.setLicensePlate("XYZ5678");
        v2.setColor("Blue");
        v2.setMileage(22000);
        vehicles.add(vehicleRepository.save(v2));

        // Customer 2 - Emily Davis (second vehicle)
        Vehicle v3 = new Vehicle();
        v3.setCustomer(customers.get(1));
        v3.setMake("Tesla");
        v3.setModel("Model 3");
        v3.setYear(2023);
        v3.setVin("5YJ3E1EA1KF123789");
        v3.setLicensePlate("TESLA01");
        v3.setColor("White");
        v3.setMileage(5000);
        vehicles.add(vehicleRepository.save(v3));

        // Customer 3 - Michael Brown
        Vehicle v4 = new Vehicle();
        v4.setCustomer(customers.get(2));
        v4.setMake("Ford");
        v4.setModel("F-150");
        v4.setYear(2020);
        v4.setVin("1FTFW1E84LFA12345");
        v4.setLicensePlate("TRUCK99");
        v4.setColor("Black");
        v4.setMileage(45000);
        vehicles.add(vehicleRepository.save(v4));

        // Customer 4 - Jessica Wilson
        Vehicle v5 = new Vehicle();
        v5.setCustomer(customers.get(3));
        v5.setMake("BMW");
        v5.setModel("X5");
        v5.setYear(2022);
        v5.setVin("5UXCR6C09M9A12345");
        v5.setLicensePlate("BMW2022");
        v5.setColor("Gray");
        v5.setMileage(12000);
        vehicles.add(vehicleRepository.save(v5));

        // Customer 5 - David Martinez
        Vehicle v6 = new Vehicle();
        v6.setCustomer(customers.get(4));
        v6.setMake("Chevrolet");
        v6.setModel("Silverado");
        v6.setYear(2021);
        v6.setVin("1GCUYGEL5MZ123456");
        v6.setLicensePlate("CHEVY21");
        v6.setColor("Red");
        v6.setMileage(30000);
        vehicles.add(vehicleRepository.save(v6));

        return vehicles;
    }

    private List<Appointment> createAppointments(List<Customer> customers, List<Vehicle> vehicles, List<User> users) {
        List<Appointment> appointments = new ArrayList<>();

        // Appointment 1 - Today, Scheduled
        Appointment a1 = new Appointment();
        a1.setCustomer(customers.get(0));
        a1.setVehicle(vehicles.get(0));
        a1.setAppointmentDate(LocalDate.now());
        a1.setAppointmentTime(LocalTime.of(10, 0));
        a1.setServiceType("Oil Change");
        a1.setDescription("Regular oil change and filter replacement");
        a1.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        a1.setEstimatedDuration(60);
        a1.setEstimatedCost(75.00);
        a1.setAssignedTo(users.get(2)); // Technician
        appointments.add(appointmentRepository.save(a1));

        // Appointment 2 - Today, Confirmed
        Appointment a2 = new Appointment();
        a2.setCustomer(customers.get(1));
        a2.setVehicle(vehicles.get(1));
        a2.setAppointmentDate(LocalDate.now());
        a2.setAppointmentTime(LocalTime.of(14, 0));
        a2.setServiceType("Brake Inspection");
        a2.setDescription("Complete brake system inspection and pad replacement if needed");
        a2.setStatus(Appointment.AppointmentStatus.CONFIRMED);
        a2.setEstimatedDuration(90);
        a2.setEstimatedCost(250.00);
        a2.setAssignedTo(users.get(2)); // Technician
        appointments.add(appointmentRepository.save(a2));

        // Appointment 3 - Tomorrow, Scheduled
        Appointment a3 = new Appointment();
        a3.setCustomer(customers.get(1));
        a3.setVehicle(vehicles.get(2));
        a3.setAppointmentDate(LocalDate.now().plusDays(1));
        a3.setAppointmentTime(LocalTime.of(9, 0));
        a3.setServiceType("Battery Check");
        a3.setDescription("Tesla battery health check and software update");
        a3.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        a3.setEstimatedDuration(45);
        a3.setEstimatedCost(0.00);
        a3.setNotes("Complimentary service for Tesla owners");
        appointments.add(appointmentRepository.save(a3));

        // Appointment 4 - Tomorrow, In Progress
        Appointment a4 = new Appointment();
        a4.setCustomer(customers.get(2));
        a4.setVehicle(vehicles.get(3));
        a4.setAppointmentDate(LocalDate.now().plusDays(1));
        a4.setAppointmentTime(LocalTime.of(11, 30));
        a4.setServiceType("Tire Rotation");
        a4.setDescription("Rotate all four tires and check alignment");
        a4.setStatus(Appointment.AppointmentStatus.IN_PROGRESS);
        a4.setEstimatedDuration(60);
        a4.setEstimatedCost(100.00);
        a4.setAssignedTo(users.get(2)); // Technician
        appointments.add(appointmentRepository.save(a4));

        // Appointment 5 - Next week, Scheduled
        Appointment a5 = new Appointment();
        a5.setCustomer(customers.get(3));
        a5.setVehicle(vehicles.get(4));
        a5.setAppointmentDate(LocalDate.now().plusDays(7));
        a5.setAppointmentTime(LocalTime.of(13, 0));
        a5.setServiceType("Annual Service");
        a5.setDescription("Complete annual service including oil change, filter replacement, and inspection");
        a5.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        a5.setEstimatedDuration(120);
        a5.setEstimatedCost(450.00);
        a5.setAssignedTo(users.get(2)); // Technician
        appointments.add(appointmentRepository.save(a5));

        // Appointment 6 - Yesterday, Completed
        Appointment a6 = new Appointment();
        a6.setCustomer(customers.get(4));
        a6.setVehicle(vehicles.get(5));
        a6.setAppointmentDate(LocalDate.now().minusDays(1));
        a6.setAppointmentTime(LocalTime.of(15, 0));
        a6.setServiceType("Engine Diagnostic");
        a6.setDescription("Check engine light diagnostic and repair");
        a6.setStatus(Appointment.AppointmentStatus.COMPLETED);
        a6.setEstimatedDuration(90);
        a6.setEstimatedCost(350.00);
        a6.setAssignedTo(users.get(2)); // Technician
        a6.setNotes("Replaced oxygen sensor");
        appointments.add(appointmentRepository.save(a6));

        return appointments;
    }
}
