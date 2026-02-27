package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.CustomerRequest;
import com.tekion.scheduler.dto.CustomerResponse;
import com.tekion.scheduler.entity.Customer;
import com.tekion.scheduler.repository.CustomerRepository;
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
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRequest customerRequest;
    private Customer customer;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();

        customerRequest = new CustomerRequest();
        customerRequest.setFirstName("Alice");
        customerRequest.setLastName("Smith");
        customerRequest.setEmail("alice.smith@example.com");
        customerRequest.setPhone("+1-555-0101");
        customerRequest.setAddress("123 Main St, San Francisco, CA 94102");

        customer = new Customer();
        customer.setId(customerId);
        customer.setFirstName("Alice");
        customer.setLastName("Smith");
        customer.setEmail("alice.smith@example.com");
        customer.setPhone("+1-555-0101");
        customer.setAddress("123 Main St, San Francisco, CA 94102");
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateCustomer_Success() {
        // Arrange
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        // Act
        CustomerResponse response = customerService.createCustomer(customerRequest);

        // Assert
        assertNotNull(response);
        assertEquals(customerId, response.getId());
        assertEquals("Alice", response.getFirstName());
        assertEquals("Smith", response.getLastName());
        assertEquals("alice.smith@example.com", response.getEmail());
        assertEquals("+1-555-0101", response.getPhone());
        assertEquals("123 Main St, San Francisco, CA 94102", response.getAddress());
        assertNotNull(response.getCreatedAt());
        assertNotNull(response.getUpdatedAt());

        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void testGetAllCustomers_Success() {
        // Arrange
        Customer customer2 = new Customer();
        customer2.setId(UUID.randomUUID());
        customer2.setFirstName("Bob");
        customer2.setLastName("Johnson");
        customer2.setEmail("bob.johnson@example.com");
        customer2.setPhone("+1-555-0102");
        customer2.setAddress("456 Oak Ave, San Francisco, CA 94103");
        customer2.setCreatedAt(LocalDateTime.now());
        customer2.setUpdatedAt(LocalDateTime.now());

        when(customerRepository.findAll()).thenReturn(Arrays.asList(customer, customer2));

        // Act
        List<CustomerResponse> responses = customerService.getAllCustomers();

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("Alice", responses.get(0).getFirstName());
        assertEquals("Bob", responses.get(1).getFirstName());

        verify(customerRepository).findAll();
    }

    @Test
    void testGetAllCustomers_EmptyList() {
        // Arrange
        when(customerRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<CustomerResponse> responses = customerService.getAllCustomers();

        // Assert
        assertNotNull(responses);
        assertEquals(0, responses.size());

        verify(customerRepository).findAll();
    }

    @Test
    void testGetCustomerById_Success() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        // Act
        CustomerResponse response = customerService.getCustomerById(customerId);

        // Assert
        assertNotNull(response);
        assertEquals(customerId, response.getId());
        assertEquals("Alice", response.getFirstName());
        assertEquals("Smith", response.getLastName());

        verify(customerRepository).findById(customerId);
    }

    @Test
    void testGetCustomerById_NotFound() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            customerService.getCustomerById(customerId);
        });

        assertTrue(exception.getMessage().contains("Customer not found with id:"));
        verify(customerRepository).findById(customerId);
    }

}

