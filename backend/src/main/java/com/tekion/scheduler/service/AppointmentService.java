package com.tekion.scheduler.service;

import com.tekion.scheduler.dto.AppointmentRequest;
import com.tekion.scheduler.dto.AppointmentResponse;
import com.tekion.scheduler.entity.Appointment;
import com.tekion.scheduler.entity.Appointment.AppointmentStatus;
import com.tekion.scheduler.entity.Customer;
import com.tekion.scheduler.entity.Vehicle;
import com.tekion.scheduler.repository.AppointmentRepository;
import com.tekion.scheduler.repository.CustomerRepository;
import com.tekion.scheduler.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(UUID id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));
        return toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsByCustomerId(UUID customerId) {
        return appointmentRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + request.getCustomerId()));

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found with id: " + request.getVehicleId()));

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setVehicle(vehicle);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setServiceType(request.getServiceType());
        appointment.setDescription(request.getDescription());
        appointment.setEstimatedCost(request.getEstimatedCost());
        appointment.setEstimatedDuration(request.getEstimatedDuration());
        appointment.setNotes(request.getNotes());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        appointment = appointmentRepository.save(appointment);
        return toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse updateAppointmentStatus(UUID id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));

        // Validate status transitions
        validateStatusTransition(appointment.getStatus(), status);

        appointment.setStatus(status);
        appointment = appointmentRepository.save(appointment);
        return toResponse(appointment);
    }

    private void validateStatusTransition(AppointmentStatus currentStatus, AppointmentStatus newStatus) {
        // Allow same status (no change)
        if (currentStatus == newStatus) {
            return;
        }

        // Define invalid transitions
        // Once COMPLETED, can only be changed with explicit confirmation
        if (currentStatus == AppointmentStatus.COMPLETED) {
            log.warn("Attempting to change COMPLETED appointment to {}", newStatus);
            // Allow the change but log it for audit purposes
        }

        // Once CANCELLED, typically shouldn't change (but allow for corrections)
        if (currentStatus == AppointmentStatus.CANCELLED) {
            log.warn("Attempting to change CANCELLED appointment to {}", newStatus);
        }

        // NO_SHOW shouldn't typically be reversed
        if (currentStatus == AppointmentStatus.NO_SHOW &&
            newStatus != AppointmentStatus.CANCELLED) {
            log.warn("Attempting to change NO_SHOW appointment to {}", newStatus);
        }
    }

    @Transactional
    public void deleteAppointment(UUID id) {
        if (!appointmentRepository.existsById(id)) {
            throw new RuntimeException("Appointment not found with id: " + id);
        }
        appointmentRepository.deleteById(id);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        String customerName = appointment.getCustomer().getFirstName() + " " + 
                              appointment.getCustomer().getLastName();
        String vehicleInfo = appointment.getVehicle().getYear() + " " + 
                            appointment.getVehicle().getMake() + " " + 
                            appointment.getVehicle().getModel();

        return new AppointmentResponse(
                appointment.getId(),
                appointment.getCustomer().getId(),
                customerName,
                appointment.getVehicle().getId(),
                vehicleInfo,
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getServiceType(),
                appointment.getDescription(),
                appointment.getStatus().name(),
                appointment.getEstimatedCost(),
                appointment.getEstimatedDuration(),
                appointment.getNotes(),
                appointment.getCreatedAt(),
                appointment.getUpdatedAt()
        );
    }
}

