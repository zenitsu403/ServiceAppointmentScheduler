package com.tekion.scheduler.service;

import com.tekion.scheduler.config.OllamaConfig;
import com.tekion.scheduler.dto.OllamaRequest;
import com.tekion.scheduler.dto.OllamaResponse;
import com.tekion.scheduler.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class LlamaService {

    private final OllamaConfig ollamaConfig;
    private final RestTemplate restTemplate = new RestTemplate();

    public String generateResponse(String prompt) {
        try {
            // Create request
            OllamaRequest request = new OllamaRequest();
            request.setModel(ollamaConfig.getModel());
            request.setPrompt(prompt);
            request.setStream(false);
            request.setTemperature(ollamaConfig.getTemperature());
            request.setMaxTokens(ollamaConfig.getMaxTokens());

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<OllamaRequest> entity = new HttpEntity<>(request, headers);

            // Call Ollama API
            log.info("Calling Ollama API with prompt: {}", prompt.substring(0, Math.min(100, prompt.length())));
            ResponseEntity<OllamaResponse> response = restTemplate.postForEntity(
                    ollamaConfig.getUrl(),
                    entity,
                    OllamaResponse.class
            );

            if (response.getBody() != null && response.getBody().getResponse() != null) {
                String aiResponse = response.getBody().getResponse();
                log.info("Ollama response received: {} characters", aiResponse.length());
                return aiResponse;
            } else {
                log.error("Empty response from Ollama");
                return "I'm sorry, I couldn't process your request. Please try again.";
            }

        } catch (Exception e) {
            log.error("Error calling Ollama API: {}", e.getMessage(), e);
            return "I'm experiencing technical difficulties. Please try again later or contact support.";
        }
    }

    public String generateAppointmentBookingPrompt(String userMessage, String conversationHistory,
                                                   java.util.Map<String, Object> collectedData,
                                                   User.UserRole userRole) {
        StringBuilder dataStatus = new StringBuilder();
        dataStatus.append("\nCurrently collected information:\n");

        if (collectedData.containsKey("firstName")) {
            dataStatus.append("✓ Name: ").append(collectedData.get("firstName"));
            if (collectedData.containsKey("lastName")) {
                dataStatus.append(" ").append(collectedData.get("lastName"));
            }
            dataStatus.append("\n");
        } else {
            dataStatus.append("✗ Customer name (NEEDED)\n");
        }

        if (collectedData.containsKey("email")) {
            dataStatus.append("✓ Email: ").append(collectedData.get("email")).append("\n");
        } else {
            dataStatus.append("✗ Email address (NEEDED)\n");
        }

        if (collectedData.containsKey("phone")) {
            dataStatus.append("✓ Phone: ").append(collectedData.get("phone")).append("\n");
        } else {
            dataStatus.append("✗ Phone number (NEEDED)\n");
        }

        if (collectedData.containsKey("make")) {
            dataStatus.append("✓ Vehicle: ");
            if (collectedData.containsKey("year")) {
                dataStatus.append(collectedData.get("year")).append(" ");
            }
            dataStatus.append(collectedData.get("make"));
            if (collectedData.containsKey("model")) {
                dataStatus.append(" ").append(collectedData.get("model"));
            }
            dataStatus.append("\n");
        } else {
            dataStatus.append("✗ Vehicle information (NEEDED)\n");
        }

        if (collectedData.containsKey("serviceType")) {
            dataStatus.append("✓ Service: ").append(collectedData.get("serviceType")).append("\n");
        } else {
            dataStatus.append("✗ Service type (NEEDED)\n");
        }

        if (collectedData.containsKey("date")) {
            dataStatus.append("✓ Date: ").append(collectedData.get("date")).append("\n");
        } else {
            dataStatus.append("✗ Preferred date (NEEDED)\n");
        }

        if (collectedData.containsKey("time")) {
            dataStatus.append("✓ Time: ").append(collectedData.get("time")).append("\n");
        } else {
            dataStatus.append("✗ Preferred time (NEEDED)\n");
        }

        boolean hasAllRequired = collectedData.containsKey("firstName") &&
                                collectedData.containsKey("email") &&
                                collectedData.containsKey("make") &&
                                collectedData.containsKey("serviceType");

        // Determine user capabilities based on role
        String roleCapabilities = getRoleCapabilities(userRole);
        boolean canCreateAppointments = userRole == User.UserRole.ADMIN ||
                                       userRole == User.UserRole.SERVICE_ADVISOR;

        String bookingInstructions = canCreateAppointments
            ? "When you have at least the required information (name, email, vehicle, service), summarize what you have and ask if they'd like to confirm the booking."
            : "IMPORTANT: This user has role " + userRole + " and CANNOT create appointments. You can help them view appointment information, but inform them they need to contact a Service Advisor or Manager to book appointments.";

        return String.format("""
                You are an AI assistant for a car dealership service department. Your job is to help users with service appointments.

                USER ROLE: %s
                %s

                Current conversation:
                %s

                %s

                User message: %s

                Instructions:
                1. Be friendly, professional, and conversational
                2. Review the collected information above
                3. If information is missing, ask for ONE piece of information at a time in a natural way
                4. Required information: customer name, email, vehicle make, and service type
                5. Helpful information: phone, vehicle year/model, date, time
                6. If the customer provides information, acknowledge it naturally
                7. %s
                8. Keep responses brief and friendly (2-3 sentences max)
                9. Don't ask for VIN unless customer mentions it

                %s

                IMPORTANT: The system will automatically detect when the customer confirms (says yes, okay, confirm, book it, etc.) and create the appointment. You just need to ask for confirmation when you have all required information.

                Respond naturally to the user's message.
                """,
                userRole,
                roleCapabilities,
                conversationHistory,
                dataStatus.toString(),
                userMessage,
                bookingInstructions,
                hasAllRequired && canCreateAppointments ? "NOTE: You have all required information. Summarize the details and ask if they'd like to proceed with booking." : "");
    }

    private String getRoleCapabilities(User.UserRole role) {
        return switch (role) {
            case ADMIN -> "CAPABILITIES: Full access - Can create, view, and manage all appointments, customers, and vehicles.";
            case SERVICE_ADVISOR -> "CAPABILITIES: Can create and manage appointments, customers, and vehicles.";
            case MANAGER -> "CAPABILITIES: Can view all information but cannot create appointments. Direct users to Service Advisors for booking.";
            case TECHNICIAN -> "CAPABILITIES: Can view appointment information only. Direct users to Service Advisors for booking.";
        };
    }
}

