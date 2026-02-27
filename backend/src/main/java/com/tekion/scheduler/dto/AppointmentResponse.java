package com.tekion.scheduler.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponse {

    private UUID id;
    private UUID customerId;
    private String customerName;
    private UUID vehicleId;
    private String vehicleInfo;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String serviceType;
    private String description;
    private String status;
    private Double estimatedCost;
    private Integer estimatedDuration;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

