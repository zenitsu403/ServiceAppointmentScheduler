package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.*;
import com.tekion.scheduler.entity.Customer;
import com.tekion.scheduler.entity.User;
import com.tekion.scheduler.entity.Vehicle;
import com.tekion.scheduler.repository.CustomerRepository;
import com.tekion.scheduler.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final LlamaService llamaService;
    private final AppointmentService appointmentService;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;

    // In-memory conversation storage (for MVP - use Redis/DB in production)
    private final Map<String, StringBuilder> conversations = new HashMap<>();
    private final Map<String, Map<String, Object>> sessionData = new HashMap<>();

    public ChatResponse chat(ChatRequest request, User.UserRole userRole) {
        log.info("Chat request from user with role: {}", userRole);
        // Generate or retrieve session ID
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
            conversations.put(sessionId, new StringBuilder());
            sessionData.put(sessionId, new HashMap<>());
        }

        // Get conversation history and session data
        StringBuilder conversationHistory = conversations.getOrDefault(sessionId, new StringBuilder());
        Map<String, Object> data = sessionData.getOrDefault(sessionId, new HashMap<>());

        // Add user message to history
        conversationHistory.append("User: ").append(request.getMessage()).append("\n");

        // Extract information from user message
        extractInformationFromMessage(request.getMessage(), data);

        // Generate AI prompt with current data and user role
        String prompt = llamaService.generateAppointmentBookingPrompt(
                request.getMessage(),
                conversationHistory.toString(),
                data,
                userRole
        );

        // Get AI response
        String aiResponse = llamaService.generateResponse(prompt);

        // Add AI response to history
        conversationHistory.append("Assistant: ").append(aiResponse).append("\n");
        conversations.put(sessionId, conversationHistory);
        sessionData.put(sessionId, data);

        // Check if ready to book appointment
        boolean appointmentCreated = false;
        UUID appointmentId = null;

        // Check if user is confirming the booking
        String lowerMessage = request.getMessage().toLowerCase();
        boolean userConfirming = lowerMessage.contains("yes") ||
                                lowerMessage.contains("confirm") ||
                                lowerMessage.contains("book it") ||
                                lowerMessage.contains("book") ||
                                lowerMessage.contains("sure") ||
                                lowerMessage.contains("okay") ||
                                lowerMessage.contains("ok") ||
                                lowerMessage.contains("proceed") ||
                                lowerMessage.contains("go ahead");

        // Check if we have all required data
        boolean hasRequiredData = data.containsKey("firstName") &&
                                 data.containsKey("email") &&
                                 data.containsKey("make") &&
                                 data.containsKey("serviceType");

        log.info("Booking check - User confirming: {}, Has required data: {}, AI response contains trigger: {}",
                 userConfirming, hasRequiredData,
                 aiResponse.contains("READY_TO_BOOK") || aiResponse.contains("CONFIRM_BOOKING"));

        // Check if user has permission to create appointments
        boolean canCreateAppointments = canCreateAppointments(userRole);

        if ((aiResponse.contains("READY_TO_BOOK") || aiResponse.contains("CONFIRM_BOOKING")) ||
            (userConfirming && hasRequiredData)) {

            if (!canCreateAppointments) {
                // User doesn't have permission to create appointments
                aiResponse = "⚠️ I apologize, but you don't have permission to create appointments. " +
                        "Your role (" + userRole + ") only allows you to view appointment information. " +
                        "Please contact a Service Advisor or Manager to book appointments.";
                log.warn("User with role {} attempted to create appointment via AI assistant", userRole);
            } else {
                try {
                    // Try to create the appointment with collected data
                    appointmentId = createAppointmentFromData(data);
                    if (appointmentId != null) {
                        appointmentCreated = true;
                        aiResponse = "✅ Great! Your appointment has been successfully booked!\n\n" +
                                "📋 **Appointment Details:**\n" +
                                "- **Customer:** " + data.get("firstName") + " " + data.get("lastName") + "\n" +
                                "- **Vehicle:** " + data.get("year") + " " + data.get("make") + " " + data.get("model") + "\n" +
                                "- **Service:** " + data.get("serviceType") + "\n" +
                                "- **Date:** " + data.get("date") + "\n" +
                                "- **Time:** " + data.get("time") + "\n\n" +
                                "You'll receive a confirmation email at " + data.get("email") + ". " +
                                "If you need to make any changes, please let me know!";

                        // Clear session data after successful booking
                        sessionData.remove(sessionId);
                        log.info("Appointment created successfully by user with role {}: {}", userRole, appointmentId);
                    }
                } catch (Exception e) {
                    log.error("Error creating appointment: {}", e.getMessage(), e);
                    aiResponse = "I apologize, but I encountered an error while creating your appointment: " +
                            e.getMessage() + ". Please try again or contact our support team.";
                }
            }
        }

        return new ChatResponse(
                aiResponse,
                sessionId,
                appointmentCreated,
                appointmentId != null ? appointmentId.toString() : null
        );
    }

    private void extractInformationFromMessage(String message, Map<String, Object> data) {
        String lowerMessage = message.toLowerCase();

        // Extract email
        Pattern emailPattern = Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b");
        Matcher emailMatcher = emailPattern.matcher(message);
        if (emailMatcher.find()) {
            data.put("email", emailMatcher.group());
        }

        // Extract phone number (various formats)
        Pattern phonePattern = Pattern.compile("\\b\\d{3}[-.]?\\d{3}[-.]?\\d{4}\\b");
        Matcher phoneMatcher = phonePattern.matcher(message);
        if (phoneMatcher.find()) {
            data.put("phone", phoneMatcher.group().replaceAll("[^0-9]", ""));
        }

        // Extract year (4 digits between 1990-2030)
        Pattern yearPattern = Pattern.compile("\\b(19[9][0-9]|20[0-3][0-9])\\b");
        Matcher yearMatcher = yearPattern.matcher(message);
        if (yearMatcher.find()) {
            data.put("year", Integer.parseInt(yearMatcher.group()));
        }

        // Extract VIN (17 characters)
        Pattern vinPattern = Pattern.compile("\\b[A-HJ-NPR-Z0-9]{17}\\b");
        Matcher vinMatcher = vinPattern.matcher(message);
        if (vinMatcher.find()) {
            data.put("vin", vinMatcher.group());
        }

        // Extract common car makes
        String[] makes = {"toyota", "honda", "ford", "chevrolet", "chevy", "bmw", "mercedes", "audi",
                         "nissan", "hyundai", "kia", "mazda", "subaru", "volkswagen", "vw", "tesla",
                         "lexus", "acura", "infiniti", "cadillac", "buick", "gmc", "ram", "jeep", "dodge"};
        for (String make : makes) {
            if (lowerMessage.contains(make)) {
                data.put("make", capitalize(make.equals("chevy") ? "Chevrolet" : make.equals("vw") ? "Volkswagen" : make));
                break;
            }
        }

        // Extract service types
        if (lowerMessage.contains("oil change") || lowerMessage.contains("oil")) {
            data.put("serviceType", "Oil Change");
        } else if (lowerMessage.contains("brake")) {
            data.put("serviceType", "Brake Service");
        } else if (lowerMessage.contains("tire")) {
            data.put("serviceType", "Tire Service");
        } else if (lowerMessage.contains("battery")) {
            data.put("serviceType", "Battery Service");
        } else if (lowerMessage.contains("transmission")) {
            data.put("serviceType", "Transmission Service");
        } else if (lowerMessage.contains("inspection") || lowerMessage.contains("check")) {
            data.put("serviceType", "Inspection");
        }

        // Try to extract name (simple heuristic: "my name is X" or "I'm X")
        Pattern namePattern = Pattern.compile("(?:my name is|i'm|i am)\\s+([A-Z][a-z]+(?:\\s+[A-Z][a-z]+)?)", Pattern.CASE_INSENSITIVE);
        Matcher nameMatcher = namePattern.matcher(message);
        if (nameMatcher.find()) {
            String fullName = nameMatcher.group(1);
            String[] parts = fullName.split("\\s+");
            if (parts.length >= 1) {
                data.put("firstName", capitalize(parts[0]));
            }
            if (parts.length >= 2) {
                data.put("lastName", capitalize(parts[1]));
            }
        }
    }

    private UUID createAppointmentFromData(Map<String, Object> data) {
        try {
            log.info("Attempting to create appointment from data: {}", data);

            // Validate required fields
            if (!data.containsKey("email") || !data.containsKey("firstName") ||
                !data.containsKey("make") || !data.containsKey("serviceType")) {
                log.warn("Missing required fields for appointment creation. Data: {}", data);
                log.warn("Has email: {}, Has firstName: {}, Has make: {}, Has serviceType: {}",
                         data.containsKey("email"), data.containsKey("firstName"),
                         data.containsKey("make"), data.containsKey("serviceType"));
                return null;
            }

            // Find or create customer
            String email = (String) data.get("email");
            Customer customer = customerRepository.findByEmail(email).orElse(null);
            UUID customerId;

            if (customer == null) {
                // Create new customer
                CustomerRequest customerRequest = new CustomerRequest();
                customerRequest.setFirstName((String) data.getOrDefault("firstName", "Unknown"));
                customerRequest.setLastName((String) data.getOrDefault("lastName", "Customer"));
                customerRequest.setEmail(email);
                customerRequest.setPhone((String) data.getOrDefault("phone", "000-000-0000"));
                customerRequest.setAddress((String) data.getOrDefault("address", ""));

                CustomerResponse customerResponse = customerService.createCustomer(customerRequest);
                customerId = customerResponse.getId();
                log.info("Created new customer: {}", customerId);
            } else {
                customerId = customer.getId();
                log.info("Found existing customer: {}", customerId);
            }

            // Find or create vehicle
            String vin = (String) data.getOrDefault("vin", generateRandomVIN());
            Vehicle vehicle = vehicleRepository.findByVin(vin).orElse(null);
            UUID vehicleId;

            if (vehicle == null) {
                // Create new vehicle
                VehicleRequest vehicleRequest = new VehicleRequest();
                vehicleRequest.setCustomerId(customerId);
                vehicleRequest.setMake((String) data.get("make"));
                vehicleRequest.setModel((String) data.getOrDefault("model", "Unknown"));
                vehicleRequest.setYear((Integer) data.getOrDefault("year", LocalDate.now().getYear()));
                vehicleRequest.setVin(vin);
                vehicleRequest.setLicensePlate((String) data.getOrDefault("licensePlate", "TEMP-" + System.currentTimeMillis()));
                vehicleRequest.setColor((String) data.getOrDefault("color", "Unknown"));
                vehicleRequest.setMileage((Integer) data.getOrDefault("mileage", 0));

                VehicleResponse vehicleResponse = vehicleService.createVehicle(vehicleRequest);
                vehicleId = vehicleResponse.getId();
                log.info("Created new vehicle: {}", vehicleId);
            } else {
                vehicleId = vehicle.getId();
                log.info("Found existing vehicle: {}", vehicleId);
            }

            // Create appointment
            AppointmentRequest appointmentRequest = new AppointmentRequest();
            appointmentRequest.setCustomerId(customerId);
            appointmentRequest.setVehicleId(vehicleId);
            appointmentRequest.setServiceType((String) data.get("serviceType"));
            appointmentRequest.setDescription((String) data.getOrDefault("description", "Service appointment booked via AI assistant"));

            // Parse date and time
            LocalDate appointmentDate = parseDate((String) data.getOrDefault("date", "tomorrow"));
            LocalTime appointmentTime = parseTime((String) data.getOrDefault("time", "10:00 AM"));

            appointmentRequest.setAppointmentDate(appointmentDate);
            appointmentRequest.setAppointmentTime(appointmentTime);
            appointmentRequest.setEstimatedCost((Double) data.getOrDefault("estimatedCost", 100.0));
            appointmentRequest.setEstimatedDuration((Integer) data.getOrDefault("estimatedDuration", 60));
            appointmentRequest.setNotes((String) data.getOrDefault("notes", ""));

            AppointmentResponse appointmentResponse = appointmentService.createAppointment(appointmentRequest);
            log.info("Created appointment: {}", appointmentResponse.getId());

            return appointmentResponse.getId();

        } catch (Exception e) {
            log.error("Error in createAppointmentFromData: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create appointment: " + e.getMessage());
        }
    }

    private LocalDate parseDate(String dateStr) {
        String lower = dateStr.toLowerCase();
        if (lower.contains("today")) {
            return LocalDate.now();
        } else if (lower.contains("tomorrow")) {
            return LocalDate.now().plusDays(1);
        } else if (lower.contains("next week")) {
            return LocalDate.now().plusWeeks(1);
        }

        // Try to parse standard date formats
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (Exception e) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("MM/dd/yyyy"));
            } catch (Exception ex) {
                return LocalDate.now().plusDays(1); // Default to tomorrow
            }
        }
    }

    private LocalTime parseTime(String timeStr) {
        try {
            // Remove spaces and convert to uppercase
            String cleaned = timeStr.replaceAll("\\s+", "").toUpperCase();

            // Handle AM/PM format
            if (cleaned.contains("AM") || cleaned.contains("PM")) {
                boolean isPM = cleaned.contains("PM");
                cleaned = cleaned.replace("AM", "").replace("PM", "");

                String[] parts = cleaned.split(":");
                int hour = Integer.parseInt(parts[0]);
                int minute = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

                if (isPM && hour != 12) hour += 12;
                if (!isPM && hour == 12) hour = 0;

                return LocalTime.of(hour, minute);
            }

            // Try standard time format
            return LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return LocalTime.of(10, 0); // Default to 10:00 AM
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    private String generateRandomVIN() {
        String chars = "ABCDEFGHJKLMNPRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder vin = new StringBuilder();
        for (int i = 0; i < 17; i++) {
            vin.append(chars.charAt(random.nextInt(chars.length())));
        }
        return vin.toString();
    }

    public void clearSession(String sessionId) {
        conversations.remove(sessionId);
        sessionData.remove(sessionId);
        log.info("Cleared conversation session: {}", sessionId);
    }

    /**
     * Check if user role has permission to create appointments
     */
    private boolean canCreateAppointments(User.UserRole role) {
        return role == User.UserRole.ADMIN ||
               role == User.UserRole.SERVICE_ADVISOR;
    }

    /**
     * Check if user role has permission to view appointments
     */
    private boolean canViewAppointments(User.UserRole role) {
        // All authenticated users can view appointments
        return true;
    }

    /**
     * Check if user role has permission to create customers
     */
    private boolean canCreateCustomers(User.UserRole role) {
        return role == User.UserRole.ADMIN ||
               role == User.UserRole.SERVICE_ADVISOR;
    }

    /**
     * Check if user role has permission to create vehicles
     */
    private boolean canCreateVehicles(User.UserRole role) {
        return role == User.UserRole.ADMIN ||
               role == User.UserRole.SERVICE_ADVISOR;
    }
}

