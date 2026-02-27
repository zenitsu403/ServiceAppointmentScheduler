package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.AuthResponse;
import com.tekion.scheduler.dto.LoginRequest;
import com.tekion.scheduler.dto.RegisterRequest;
import com.tekion.scheduler.entity.User;
import com.tekion.scheduler.repository.UserRepository;
import com.tekion.scheduler.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private org.springframework.security.authentication.AuthenticationManager authenticationManager;

    @Mock
    private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setFirstName("John");
        registerRequest.setLastName("Doe");
        registerRequest.setEmail("john.doe@tekion.com");
        registerRequest.setPassword("SecurePass123!");
        registerRequest.setPhone("+1-555-0100");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("john.doe@tekion.com");
        loginRequest.setPassword("SecurePass123!");

        user = new User();
        user.setId(UUID.randomUUID());
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("john.doe@tekion.com");
        user.setPasswordHash("$2a$10$hashedPassword");
        user.setPhone("+1-555-0100");
        user.setRole(User.UserRole.SERVICE_ADVISOR);
        user.setActive(true);
    }

    @Test
    void testRegister_Success() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(
            org.springframework.security.core.userdetails.User.builder()
                .username("john.doe@tekion.com")
                .password("$2a$10$hashedPassword")
                .authorities("ROLE_SERVICE_ADVISOR")
                .build()
        );
        when(jwtUtil.generateToken(any(org.springframework.security.core.userdetails.UserDetails.class)))
            .thenReturn("mock-jwt-token");

        // Act
        AuthResponse response = authService.register(registerRequest);

        // Assert
        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("john.doe@tekion.com", response.getEmail());
        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals("SERVICE_ADVISOR", response.getRole());

        verify(userRepository).existsByEmail("john.doe@tekion.com");
        verify(passwordEncoder).encode("SecurePass123!");
        verify(userRepository).save(any(User.class));
        verify(userDetailsService).loadUserByUsername("john.doe@tekion.com");
        verify(jwtUtil).generateToken(any(org.springframework.security.core.userdetails.UserDetails.class));
    }

    @Test
    void testRegister_EmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.register(registerRequest);
        });

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository).existsByEmail("john.doe@tekion.com");
        verify(userRepository, never()).save(any(User.class));
        verify(jwtUtil, never()).generateToken(any(org.springframework.security.core.userdetails.UserDetails.class));
    }

    @Test
    void testLogin_Success() {
        // Arrange
        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(
            org.springframework.security.core.userdetails.User.builder()
                .username("john.doe@tekion.com")
                .password("$2a$10$hashedPassword")
                .authorities("ROLE_SERVICE_ADVISOR")
                .build()
        );
        when(jwtUtil.generateToken(any(org.springframework.security.core.userdetails.UserDetails.class)))
            .thenReturn("mock-jwt-token");

        // Act
        AuthResponse response = authService.login(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("john.doe@tekion.com", response.getEmail());
        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals("SERVICE_ADVISOR", response.getRole());

        verify(authenticationManager).authenticate(any());
        verify(userRepository).findByEmail("john.doe@tekion.com");
        verify(userDetailsService).loadUserByUsername("john.doe@tekion.com");
        verify(jwtUtil).generateToken(any(org.springframework.security.core.userdetails.UserDetails.class));
    }

    @Test
    void testLogin_UserNotFound() {
        // Arrange
        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(loginRequest);
        });

        assertEquals("User not found", exception.getMessage());
        verify(authenticationManager).authenticate(any());
        verify(userRepository).findByEmail("john.doe@tekion.com");
        verify(jwtUtil, never()).generateToken(any(org.springframework.security.core.userdetails.UserDetails.class));
    }

    @Test
    void testLogin_InvalidPassword() {
        // Arrange
        when(authenticationManager.authenticate(any()))
            .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Bad credentials"));

        // Act & Assert
        org.springframework.security.authentication.BadCredentialsException exception =
            assertThrows(org.springframework.security.authentication.BadCredentialsException.class, () -> {
            authService.login(loginRequest);
        });

        assertEquals("Bad credentials", exception.getMessage());
        verify(authenticationManager).authenticate(any());
        verify(userRepository, never()).findByEmail(anyString());
        verify(jwtUtil, never()).generateToken(any(org.springframework.security.core.userdetails.UserDetails.class));
    }
}

