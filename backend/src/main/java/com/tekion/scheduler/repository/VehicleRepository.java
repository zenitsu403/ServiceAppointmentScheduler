package com.tekion.scheduler.repository;

import com.tekion.scheduler.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
    
    List<Vehicle> findByCustomerId(UUID customerId);
    
    Optional<Vehicle> findByVin(String vin);
    
    boolean existsByVin(String vin);
}

