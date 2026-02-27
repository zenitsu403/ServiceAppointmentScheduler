package com.tekion.scheduler.controller;

import com.tekion.scheduler.dto.ChatRequest;
import com.tekion.scheduler.dto.ChatResponse;
import com.tekion.scheduler.entity.User;
import com.tekion.scheduler.repository.UserRepository;
import com.tekion.scheduler.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Tag(name = "AI Chat Assistant", description = "AI-powered chat assistant for appointment booking using Llama 3.1")
@SecurityRequirement(name = "bearerAuth")
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Chat with AI assistant",
        description = "Send a message to the AI assistant. The assistant helps with appointment booking and provides information. " +
                     "Role-based permissions apply: ADMIN and SERVICE_ADVISOR can create appointments via AI, " +
                     "while MANAGER and TECHNICIAN can only view information."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Chat response received successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - authentication required")
    })
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request,
                                             Authentication authentication) {
        // Get user role from authentication
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatResponse response = chatService.chat(request, user.getRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/session/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(
        summary = "Clear chat session",
        description = "Clear the conversation history for a specific chat session"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Session cleared successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<Void> clearSession(
            @Parameter(description = "Chat session ID") @PathVariable String sessionId) {
        chatService.clearSession(sessionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/health")
    @Operation(
        summary = "Chat service health check",
        description = "Check if the chat service is running"
    )
    @ApiResponse(responseCode = "200", description = "Service is healthy")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Chat service is running");
    }
}

