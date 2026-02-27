package com.tekion.scheduler.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {

    private UUID id;
    private UUID customerId;
    private String make;
    private String model;
    private Integer year;
    private String vin;
    private String licensePlate;
    private String color;
    private Integer mileage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

