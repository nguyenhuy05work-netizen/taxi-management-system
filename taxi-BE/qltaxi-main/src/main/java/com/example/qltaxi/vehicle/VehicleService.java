package com.example.qltaxi.vehicle;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.qltaxi.driver.Driver;
import com.example.qltaxi.driver.DriverRepository;
import com.example.qltaxi.dto.VehicleRequest;
import com.example.qltaxi.dto.VehicleResponse;

@Service
public class VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private DriverRepository driverRepository;

    public List<VehicleResponse> findAll() {
        return vehicleRepository.findAll().stream().map(this::toResponse).toList();
    }

    public VehicleResponse getById(Long id) {
        Vehicle v = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy xe"));
        return toResponse(v);
    }

    public VehicleResponse create(VehicleRequest req) {
        if (req.getPlate() == null || req.getPlate().isBlank()) {
            throw new RuntimeException("Biển số không được để trống");
        }
        String plate = req.getPlate().trim();
        if (vehicleRepository.existsByPlateIgnoreCase(plate)) {
            throw new RuntimeException("Biển số đã tồn tại");
        }
        Vehicle v = new Vehicle();
        v.setPlate(plate);
        v.setModel(req.getModel() != null ? req.getModel().trim() : "");
        v.setStatus(parseStatus(req.getStatus()));
        v.setAssignedDriver(resolveDriver(req.getAssignedDriverId()));
        return toResponse(vehicleRepository.save(v));
    }

    public VehicleResponse update(Long id, VehicleRequest req) {
        Vehicle v = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy xe"));
        if (req.getPlate() != null && !req.getPlate().isBlank()) {
            String plate = req.getPlate().trim();
            vehicleRepository.findByPlateIgnoreCase(plate).ifPresent(other -> {
                if (!other.getId().equals(id)) {
                    throw new RuntimeException("Biển số đã tồn tại");
                }
            });
            v.setPlate(plate);
        }
        if (req.getModel() != null) {
            v.setModel(req.getModel().trim());
        }
        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            v.setStatus(parseStatus(req.getStatus()));
        }
        if (req.getAssignedDriverId() != null) {
            v.setAssignedDriver(resolveDriver(req.getAssignedDriverId()));
        }
        return toResponse(vehicleRepository.save(v));
    }

    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy xe");
        }
        vehicleRepository.deleteById(id);
    }

    private Driver resolveDriver(Long id) {
        if (id == null) {
            return null;
        }
        return driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài xế gán xe"));
    }

    private VehicleStatus parseStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return VehicleStatus.AVAILABLE;
        }
        try {
            return VehicleStatus.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Trạng thái xe không hợp lệ: " + raw);
        }
    }

    private VehicleResponse toResponse(Vehicle v) {
        Driver d = v.getAssignedDriver();
        return new VehicleResponse(
                v.getId(),
                v.getPlate(),
                v.getModel(),
                v.getStatus() != null ? v.getStatus().name() : VehicleStatus.AVAILABLE.name(),
                d != null ? d.getId() : null,
                d != null ? d.getName() : null);
    }
}
