package com.example.qltaxi.vehicle;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByPlateIgnoreCase(String plate);

    boolean existsByPlateIgnoreCase(String plate);

    Optional<Vehicle> findFirstByAssignedDriverId(Long assignedDriverId);

    List<Vehicle> findAllByAssignedDriverId(Long assignedDriverId);
}
