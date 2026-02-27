package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.AppointmentRequest;
import com.tekion.scheduler.dto.AppointmentResponse;
import com.tekion.scheduler.entity.Appointment;
import com.tekion.scheduler.entity.Customer;
import com.tekion.scheduler.entity.Vehicle;
import com.tekion.scheduler.repository.AppointmentRepository;
import com.tekion.scheduler.repository.CustomerRepository;
import com.tekion.scheduler.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private AppointmentRequest appointmentRequest;
    private Appointment appointment;
    private Customer customer;
    private Vehicle vehicle;
    private UUID appointmentId;
    private UUID customerId;
    private UUID vehicleId;

    @BeforeEach
    void setUp() {
        appointmentId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        vehicleId = UUID.randomUUID();

        customer = new Customer();
        customer.setId(customerId);
        customer.setFirstName("Alice");
        customer.setLastName("Smith");

        vehicle = new Vehicle();
        vehicle.setId(vehicleId);
        vehicle.setCustomer(customer);
        vehicle.setMake("Toyota");
        vehicle.setModel("Camry");
        vehicle.setYear(2022);

        appointmentRequest = new AppointmentRequest();
        appointmentRequest.setCustomerId(customerId);
        appointmentRequest.setVehicleId(vehicleId);
        appointmentRequest.setAppointmentDate(LocalDate.of(2026, 2, 25));
        appointmentRequest.setAppointmentTime(LocalTime.of(10, 0));
        appointmentRequest.setServiceType("Oil Change");
        appointmentRequest.setDescription("Regular oil change and filter replacement");
        appointmentRequest.setEstimatedCost(75.0);
        appointmentRequest.setEstimatedDuration(60);

        appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setCustomer(customer);
        appointment.setVehicle(vehicle);
        appointment.setAppointmentDate(LocalDate.of(2026, 2, 25));
        appointment.setAppointmentTime(LocalTime.of(10, 0));
        appointment.setServiceType("Oil Change");
        appointment.setDescription("Regular oil change and filter replacement");
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
        appointment.setEstimatedCost(75.0);
        appointment.setEstimatedDuration(60);
        appointment.setCreatedAt(LocalDateTime.now());
        appointment.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateAppointment_Success() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        // Act
        AppointmentResponse response = appointmentService.createAppointment(appointmentRequest);

        // Assert
        assertNotNull(response);
        assertEquals(appointmentId, response.getId());
        assertEquals(customerId, response.getCustomerId());
        assertEquals(vehicleId, response.getVehicleId());
        assertEquals(LocalDate.of(2026, 2, 25), response.getAppointmentDate());
        assertEquals(LocalTime.of(10, 0), response.getAppointmentTime());
        assertEquals("Oil Change", response.getServiceType());
        assertEquals("SCHEDULED", response.getStatus());
        assertEquals(75.0, response.getEstimatedCost());
        assertEquals(60, response.getEstimatedDuration());

        verify(customerRepository).findById(customerId);
        verify(vehicleRepository).findById(vehicleId);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void testCreateAppointment_CustomerNotFound() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            appointmentService.createAppointment(appointmentRequest);
        });

        assertTrue(exception.getMessage().contains("Customer not found with id:"));
        verify(customerRepository).findById(customerId);
        verify(vehicleRepository, never()).findById(any());
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void testCreateAppointment_VehicleNotFound() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            appointmentService.createAppointment(appointmentRequest);
        });

        assertTrue(exception.getMessage().contains("Vehicle not found with id:"));
        verify(customerRepository).findById(customerId);
        verify(vehicleRepository).findById(vehicleId);
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void testGetAllAppointments_Success() {
        // Arrange
        when(appointmentRepository.findAll()).thenReturn(Arrays.asList(appointment));

        // Act
        List<AppointmentResponse> responses = appointmentService.getAllAppointments();

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Oil Change", responses.get(0).getServiceType());

        verify(appointmentRepository).findAll();
    }

    @Test
    void testGetAppointmentById_Success() {
        // Arrange
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        // Act
        AppointmentResponse response = appointmentService.getAppointmentById(appointmentId);

        // Assert
        assertNotNull(response);
        assertEquals(appointmentId, response.getId());

        verify(appointmentRepository).findById(appointmentId);
    }

    @Test
    void testGetAppointmentById_NotFound() {
        // Arrange
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            appointmentService.getAppointmentById(appointmentId);
        });

        assertTrue(exception.getMessage().contains("Appointment not found with id:"));
    }
}

