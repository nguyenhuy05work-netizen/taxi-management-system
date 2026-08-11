package com.example.qltaxi.driver;

import com.example.qltaxi.common.util.SecurityUtil;
import com.example.qltaxi.dto.Request.CreateDriverRequest;
import com.example.qltaxi.dto.DriverDetailResponse;
import com.example.qltaxi.user.User;
import com.example.qltaxi.user.UserRepository;
import com.example.qltaxi.user.Role;
import com.example.qltaxi.vehicle.Vehicle;
import com.example.qltaxi.vehicle.VehicleStatus;
import com.example.qltaxi.vehicle.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DriverService {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private VehicleRepository vehicleRepository;

    // ================= ADMIN =================

    // 🔥 GET ALL
    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    // 🔥 CREATE DRIVER (ADMIN) + optional assign initial vehicle
    public Driver createDriver(CreateDriverRequest request) {
        if (request == null) {
            throw new RuntimeException("Thiếu request tạo tài xế");
        }
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new RuntimeException("Thiếu username");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new RuntimeException("Thiếu password");
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(Role.DRIVER);

        User savedUser = userRepository.save(user);

        Driver driver = new Driver();
        driver.setUser(savedUser);
        driver.setStatus(DriverStatus.OFFLINE);

        Driver savedDriver = driverRepository.save(driver);

        if (request.getVehicleId() != null) {
            assignVehicleToDriver(savedDriver.getId(), request.getVehicleId());
        }

        return savedDriver;
    }

    // 🔥 DELETE
    @Transactional
    public void deleteDriver(Long id) {
        // Gỡ gán xe trước khi xóa driver để tránh lỗi ràng buộc khóa ngoại
        List<Vehicle> assigned = vehicleRepository.findAllByAssignedDriverId(id);
        for (Vehicle v : assigned) {
            v.setAssignedDriver(null);
        }
        vehicleRepository.saveAll(assigned);
        driverRepository.deleteById(id);
    }

    // 🔥 ADMIN update status
    public Driver updateStatusByAdmin(Long id, DriverStatus status) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy driver"));

        driver.setStatus(status);
        return driverRepository.save(driver);
    }

    public DriverDetailResponse getDriverDetailByAdmin(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy driver"));

        DriverDetailResponse res = new DriverDetailResponse();
        res.setId(driver.getId());
        res.setStatus(driver.getStatus() != null ? driver.getStatus().name() : null);
        res.setLatitude(driver.getLatitude());
        res.setLongitude(driver.getLongitude());

        if (driver.getUser() != null) {
            res.setUsername(driver.getUser().getUsername());
            res.setPhone(driver.getUser().getPhone());
        }

        vehicleRepository.findFirstByAssignedDriverId(driver.getId()).ifPresent(v -> {
            res.setAssignedVehicle(new DriverDetailResponse.VehicleSummary(
                    v.getId(),
                    v.getPlate(),
                    v.getModel(),
                    v.getStatus() != null ? v.getStatus().name() : null));
        });

        return res;
    }

    // 🔥 Assign exactly one vehicle to driver (simple model for FE)
    @Transactional
    public void assignVehicleToDriver(Long driverId, Long vehicleId) {
        if (driverId == null || vehicleId == null) {
            throw new RuntimeException("driverId/vehicleId không hợp lệ");
        }

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy driver"));

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy xe"));

        // Only allow vehicles that are currently "available" to be assigned.
        // (If you want re-assign busy vehicles, relax this check.)
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new RuntimeException("Chỉ có thể gán xe đang AVAILABLE");
        }

        // Unassign all vehicles currently assigned to this driver (keep 1 vehicle model).
        List<Vehicle> assignedToDriver = vehicleRepository.findAllByAssignedDriverId(driverId);
        for (Vehicle v : assignedToDriver) {
            v.setAssignedDriver(null);
        }
        vehicleRepository.saveAll(assignedToDriver);

        // Assign the chosen vehicle to this driver.
        vehicle.setAssignedDriver(driver);
        vehicleRepository.save(vehicle);
    }

    // ================= DRIVER =================

    // 🔥 LẤY DRIVER HIỆN TẠI
    public Driver getMyInfo() {
        String username = SecurityUtil.getCurrentUsername();

        return driverRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy driver"));
    }

    // 🔥 DRIVER update location
    public Driver updateMyLocation(Double lat, Double lng) {
        Driver driver = getMyInfo();

        driver.setLatitude(lat);
        driver.setLongitude(lng);

        return driverRepository.save(driver);
    }

    // 🔥 DRIVER update status
    public Driver updateMyStatus(DriverStatus status) {
        Driver driver = getMyInfo();

        driver.setStatus(status);

        return driverRepository.save(driver);
    }
}