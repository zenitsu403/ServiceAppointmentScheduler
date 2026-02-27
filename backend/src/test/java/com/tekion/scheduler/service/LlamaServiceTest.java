package com.tekion.scheduler.service;

import com.tekion.scheduler.config.OllamaConfig;
import com.tekion.scheduler.dto.OllamaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LlamaServiceTest {

    @Mock
    private OllamaConfig ollamaConfig;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private LlamaService llamaService;

    @BeforeEach
    void setUp() {
        lenient().when(ollamaConfig.getUrl()).thenReturn("http://localhost:11434/api/generate");
        lenient().when(ollamaConfig.getModel()).thenReturn("llama3.1:8b");
        lenient().when(ollamaConfig.getTemperature()).thenReturn(0.7);
        lenient().when(ollamaConfig.getMaxTokens()).thenReturn(500);

        // Inject the mocked RestTemplate
        ReflectionTestUtils.setField(llamaService, "restTemplate", restTemplate);
    }

    @Test
    void testGenerateResponse_Success() {
        // Arrange
        String prompt = "Hello, I need to book a service appointment.";
        
        OllamaResponse mockResponse = new OllamaResponse();
        mockResponse.setResponse("Hello! I'd be happy to help you book a service appointment.");
        mockResponse.setDone(true);

        ResponseEntity<OllamaResponse> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate.postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(OllamaResponse.class)
        )).thenReturn(responseEntity);

        // Act
        String response = llamaService.generateResponse(prompt);

        // Assert
        assertNotNull(response);
        assertTrue(response.contains("service appointment"));
        
        verify(restTemplate).postForEntity(
            eq("http://localhost:11434/api/generate"),
            any(HttpEntity.class),
            eq(OllamaResponse.class)
        );
    }

    @Test
    void testGenerateResponse_NullResponseBody() {
        // Arrange
        String prompt = "Hello";

        ResponseEntity<OllamaResponse> responseEntity = ResponseEntity.ok(null);
        
        when(restTemplate.postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(OllamaResponse.class)
        )).thenReturn(responseEntity);

        // Act
        String response = llamaService.generateResponse(prompt);

        // Assert
        assertEquals("I'm sorry, I couldn't process your request. Please try again.", response);
    }

    @Test
    void testGenerateResponse_NullResponse() {
        // Arrange
        String prompt = "Hello";
        
        OllamaResponse mockResponse = new OllamaResponse();
        mockResponse.setResponse(null);
        mockResponse.setDone(true);

        ResponseEntity<OllamaResponse> responseEntity = ResponseEntity.ok(mockResponse);
        
        when(restTemplate.postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(OllamaResponse.class)
        )).thenReturn(responseEntity);

        // Act
        String response = llamaService.generateResponse(prompt);

        // Assert
        assertEquals("I'm sorry, I couldn't process your request. Please try again.", response);
    }

    @Test
    void testGenerateResponse_Exception() {
        // Arrange
        String prompt = "Hello";

        when(restTemplate.postForEntity(
            anyString(),
            any(HttpEntity.class),
            eq(OllamaResponse.class)
        )).thenThrow(new RuntimeException("Connection error"));

        // Act
        String response = llamaService.generateResponse(prompt);

        // Assert
        assertEquals("I'm experiencing technical difficulties. Please try again later or contact support.", response);
    }

    @Test
    void testGenerateAppointmentBookingPrompt_WithoutHistory() {
        // Arrange
        String userMessage = "I need an oil change";
        String conversationHistory = "";
        java.util.Map<String, Object> collectedData = new java.util.HashMap<>();

        // Act
        String prompt = llamaService.generateAppointmentBookingPrompt(
            userMessage, conversationHistory, collectedData, com.tekion.scheduler.entity.User.UserRole.SERVICE_ADVISOR);

        // Assert
        assertNotNull(prompt);
        assertTrue(prompt.contains("AI assistant for a car dealership"));
        assertTrue(prompt.contains(userMessage));
        assertTrue(prompt.contains("SERVICE_ADVISOR"));
    }

    @Test
    void testGenerateAppointmentBookingPrompt_WithHistory() {
        // Arrange
        String userMessage = "My car is a Toyota Camry 2022.";
        String conversationHistory = "User: Hello\\nAssistant: Hello!";
        java.util.Map<String, Object> collectedData = new java.util.HashMap<>();

        // Act
        String prompt = llamaService.generateAppointmentBookingPrompt(
            userMessage, conversationHistory, collectedData, com.tekion.scheduler.entity.User.UserRole.ADMIN);

        // Assert
        assertNotNull(prompt);
        assertTrue(prompt.contains(conversationHistory));
        assertTrue(prompt.contains(userMessage));
        assertTrue(prompt.contains("Customer name") || prompt.contains("NEEDED"));
        assertTrue(prompt.contains("Vehicle information") || prompt.contains("NEEDED"));
        assertTrue(prompt.contains("ADMIN"));
    }

    @Test
    void testGenerateAppointmentBookingPrompt_TechnicianRole() {
        // Arrange
        String userMessage = "I want to book an appointment";
        String conversationHistory = "";
        java.util.Map<String, Object> collectedData = new java.util.HashMap<>();

        // Act
        String prompt = llamaService.generateAppointmentBookingPrompt(
            userMessage, conversationHistory, collectedData, com.tekion.scheduler.entity.User.UserRole.TECHNICIAN);

        // Assert
        assertNotNull(prompt);
        assertTrue(prompt.contains("TECHNICIAN"));
        assertTrue(prompt.contains("CANNOT create appointments") ||
                   prompt.contains("view appointment information only"));
    }

    @Test
    void testGenerateAppointmentBookingPrompt_ManagerRole() {
        // Arrange
        String userMessage = "Show me appointments";
        String conversationHistory = "";
        java.util.Map<String, Object> collectedData = new java.util.HashMap<>();

        // Act
        String prompt = llamaService.generateAppointmentBookingPrompt(
            userMessage, conversationHistory, collectedData, com.tekion.scheduler.entity.User.UserRole.MANAGER);

        // Assert
        assertNotNull(prompt);
        assertTrue(prompt.contains("MANAGER"));
        assertTrue(prompt.contains("CANNOT create appointments") ||
                   prompt.contains("cannot create"));
    }
}

