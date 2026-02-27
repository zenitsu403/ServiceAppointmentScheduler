package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.VehicleRequest;
import com.tekion.scheduler.dto.VehicleResponse;
import com.tekion.scheduler.entity.Customer;
import com.tekion.scheduler.entity.Vehicle;
import com.tekion.scheduler.repository.CustomerRepository;
import com.tekion.scheduler.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private VehicleService vehicleService;

    private VehicleRequest vehicleRequest;
    private Vehicle vehicle;
    private Customer customer;
    private UUID vehicleId;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        vehicleId = UUID.randomUUID();
        customerId = UUID.randomUUID();

        customer = new Customer();
        customer.setId(customerId);
        customer.setFirstName("Alice");
        customer.setLastName("Smith");
        customer.setEmail("alice.smith@example.com");

        vehicleRequest = new VehicleRequest();
        vehicleRequest.setCustomerId(customerId);
        vehicleRequest.setMake("Toyota");
        vehicleRequest.setModel("Camry");
        vehicleRequest.setYear(2022);
        vehicleRequest.setVin("1HGBH41JXMN109186");
        vehicleRequest.setLicensePlate("ABC123");
        vehicleRequest.setColor("Silver");
        vehicleRequest.setMileage(15000);

        vehicle = new Vehicle();
        vehicle.setId(vehicleId);
        vehicle.setCustomer(customer);
        vehicle.setMake("Toyota");
        vehicle.setModel("Camry");
        vehicle.setYear(2022);
        vehicle.setVin("1HGBH41JXMN109186");
        vehicle.setLicensePlate("ABC123");
        vehicle.setColor("Silver");
        vehicle.setMileage(15000);
        vehicle.setCreatedAt(LocalDateTime.now());
        vehicle.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateVehicle_Success() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);

        // Act
        VehicleResponse response = vehicleService.createVehicle(vehicleRequest);

        // Assert
        assertNotNull(response);
        assertEquals(vehicleId, response.getId());
        assertEquals(customerId, response.getCustomerId());
        assertEquals("Toyota", response.getMake());
        assertEquals("Camry", response.getModel());
        assertEquals(2022, response.getYear());
        assertEquals("1HGBH41JXMN109186", response.getVin());
        assertEquals("ABC123", response.getLicensePlate());
        assertEquals("Silver", response.getColor());
        assertEquals(15000, response.getMileage());

        verify(customerRepository).findById(customerId);
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    void testCreateVehicle_CustomerNotFound() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            vehicleService.createVehicle(vehicleRequest);
        });

        assertTrue(exception.getMessage().contains("Customer not found with id:"));
        verify(customerRepository).findById(customerId);
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void testGetAllVehicles_Success() {
        // Arrange
        Vehicle vehicle2 = new Vehicle();
        vehicle2.setId(UUID.randomUUID());
        vehicle2.setCustomer(customer);
        vehicle2.setMake("Honda");
        vehicle2.setModel("Accord");
        vehicle2.setYear(2021);
        vehicle2.setVin("2HGBH41JXMN109187");
        vehicle2.setLicensePlate("XYZ789");
        vehicle2.setColor("Blue");
        vehicle2.setMileage(20000);
        vehicle2.setCreatedAt(LocalDateTime.now());
        vehicle2.setUpdatedAt(LocalDateTime.now());

        when(vehicleRepository.findAll()).thenReturn(Arrays.asList(vehicle, vehicle2));

        // Act
        List<VehicleResponse> responses = vehicleService.getAllVehicles();

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("Toyota", responses.get(0).getMake());
        assertEquals("Honda", responses.get(1).getMake());

        verify(vehicleRepository).findAll();
    }

    @Test
    void testGetVehicleById_Success() {
        // Arrange
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.of(vehicle));

        // Act
        VehicleResponse response = vehicleService.getVehicleById(vehicleId);

        // Assert
        assertNotNull(response);
        assertEquals(vehicleId, response.getId());
        assertEquals("Toyota", response.getMake());

        verify(vehicleRepository).findById(vehicleId);
    }

    @Test
    void testGetVehicleById_NotFound() {
        // Arrange
        when(vehicleRepository.findById(vehicleId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            vehicleService.getVehicleById(vehicleId);
        });

        assertTrue(exception.getMessage().contains("Vehicle not found with id:"));
        verify(vehicleRepository).findById(vehicleId);
    }
}

