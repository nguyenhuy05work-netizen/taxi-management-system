package com.example.qltaxi.trip.controller;

import java.util.List;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.qltaxi.common.util.SecurityUtil;
import com.example.qltaxi.trip.Trip;
import com.example.qltaxi.trip.TripStatus;
import com.example.qltaxi.trip.repository.TripRepository;
import com.example.qltaxi.trip.service.TripService;
import com.example.qltaxi.driver.Driver;
import com.example.qltaxi.driver.DriverRepository;

@RestController("appTripController")
@RequestMapping("/trips")
public class TripController {

    @Autowired
    private TripService tripService;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private DriverRepository driverRepository;

    // ================= CUSTOMER =================

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public Trip create(@RequestBody Trip trip) {
        return tripService.createTrip(trip);
    }

    @GetMapping("/my-trip")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<Trip> getMyCustomerTrips() {
        return tripService.getMyCustomerTrips();
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Trip cancelTrip(@PathVariable Long id) {
        return tripService.cancelTrip(id);
    }

    // ================= DRIVER =================

    @GetMapping("/available")
    @PreAuthorize("hasRole('DRIVER')")
    public List<Trip> getAvailableTrips() {

        String username = SecurityUtil.getCurrentUsername();

        Driver driver = driverRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy driver"));

        return tripRepository.findByStatusAndDriverIsNull(TripStatus.PENDING)
                .stream()
                .filter(t -> {
                    if (t.getRejectedDriverIds() == null) return true;

                    List<String> rejected = Arrays.asList(t.getRejectedDriverIds().split(","));

                    return !rejected.contains(driver.getId().toString());
                })
                .toList();
    }

    @GetMapping("/driver/my-trip")
    @PreAuthorize("hasRole('DRIVER')")
    public List<Trip> getMyTrips() {
        return tripService.getMyTrips();
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('DRIVER')")
    public Trip acceptTrip(@PathVariable Long id) {
        return tripService.acceptTrip(id);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('DRIVER')")
    public Trip rejectTrip(@PathVariable Long id) {
        return tripService.rejectTrip(id);
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('DRIVER')")
    public Trip start(@PathVariable Long id) {
        return tripService.startTrip(id);
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('DRIVER')")
    public Trip complete(@PathVariable Long id) {
        return tripService.completeTrip(id);
    }
    @PostMapping("/{id}/pickup")
@PreAuthorize("hasRole('DRIVER')")
public Trip pickup(@PathVariable Long id) {
    return tripService.pickupTrip(id);
}
}