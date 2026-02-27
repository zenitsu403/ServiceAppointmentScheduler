package com.tekion.scheduler.repository;

import com.tekion.scheduler.entity.Appointment;
import com.tekion.scheduler.entity.Appointment.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    
    List<Appointment> findByCustomerId(UUID customerId);
    
    List<Appointment> findByVehicleId(UUID vehicleId);
    
    List<Appointment> findByAppointmentDate(LocalDate date);
    
    List<Appointment> findByStatus(AppointmentStatus status);
    
    List<Appointment> findByAppointmentDateBetween(LocalDate startDate, LocalDate endDate);
}

