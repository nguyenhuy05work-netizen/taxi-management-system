package com.example.qltaxi.driver;

import com.example.qltaxi.dto.DriverDetailResponse;
import com.example.qltaxi.dto.Request.CreateDriverRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class DriverController {

    @Autowired
    private DriverService driverService;

    // ================= ADMIN =================

    // GET ALL DRIVERS
    @GetMapping("/admin/drivers")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Driver> getDrivers() {
        return driverService.getAllDrivers();
    }

    // CREATE DRIVER
    @PostMapping("/admin/drivers")
    @PreAuthorize("hasRole('ADMIN')")
    public Driver createDriver(@RequestBody CreateDriverRequest request) {
        return driverService.createDriver(request);
    }

    // DELETE DRIVER
    @DeleteMapping("/admin/drivers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteDriver(@PathVariable Long id) {
        driverService.deleteDriver(id);
    }

    // GET DRIVER DETAIL (kèm xe đang gán)
    @GetMapping("/admin/drivers/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DriverDetailResponse getDriverDetail(@PathVariable Long id) {
        return driverService.getDriverDetailByAdmin(id);
    }

    // ADMIN UPDATE STATUS
    @PutMapping("/admin/drivers/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Driver updateStatusByAdmin(
            @PathVariable Long id,
            @RequestParam DriverStatus status
    ) {
        return driverService.updateStatusByAdmin(id, status);
    }

    // ADMIN assign / change vehicle for a driver
    @PutMapping("/admin/drivers/{id}/vehicle")
    @PreAuthorize("hasRole('ADMIN')")
    public DriverDetailResponse assignVehicleByAdmin(
            @PathVariable Long id,
            @RequestParam Long vehicleId
    ) {
        driverService.assignVehicleToDriver(id, vehicleId);
        return driverService.getDriverDetailByAdmin(id);
    }

    // ================= DRIVER =================

    //  GET MY INFO
    @GetMapping("/driver/me")
    @PreAuthorize("hasRole('DRIVER')")
    public Driver getMe() {
        return driverService.getMyInfo();
    }

    //  UPDATE LOCATION
    @PutMapping("/driver/location")
    @PreAuthorize("hasRole('DRIVER')")
    public Driver updateLocation(
        @RequestParam Double latitude,
        @RequestParam Double longitude
    ) {
        return driverService.updateMyLocation(latitude, longitude);
    }

    //  UPDATE STATUS
    @PutMapping("/driver/status")
    @PreAuthorize("hasRole('DRIVER')")
    public Driver updateMyStatus(
            @RequestParam DriverStatus status
    ) {
        return driverService.updateMyStatus(status);
    }
}