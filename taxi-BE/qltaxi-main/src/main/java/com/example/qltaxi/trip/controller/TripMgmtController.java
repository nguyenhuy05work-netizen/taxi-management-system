package com.example.qltaxi.trip.controller;

import com.example.qltaxi.dto.AssignTripRequest;
import com.example.qltaxi.dto.TripRequest;
import com.example.qltaxi.dto.TripResponse;
import com.example.qltaxi.trip.TripService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trip-mgmt")
public class TripMgmtController {

    // This is the "management" TripService (bean name: mgmtTripService)
    @Autowired
    private TripService tripService;

    @GetMapping
    public List<TripResponse> findAll() {
        return tripService.findAll();
    }

    @GetMapping("/{id}")
    public TripResponse getById(@PathVariable Long id) {
        return tripService.getById(id);
    }

    @PostMapping
    public TripResponse create(@RequestBody TripRequest req) {
        return tripService.create(req);
    }

    @PutMapping("/{id}")
    public TripResponse update(@PathVariable Long id, @RequestBody TripRequest req) {
        return tripService.update(id, req);
    }

    @PatchMapping("/{id}/assign")
    public TripResponse assign(@PathVariable Long id, @RequestBody AssignTripRequest req) {
        return tripService.assign(id, req);
    }

    @PatchMapping("/{id}/start")
    public TripResponse start(@PathVariable Long id) {
        return tripService.start(id);
    }

    @PatchMapping("/{id}/pickup")
    public TripResponse pickup(@PathVariable Long id) {
        return tripService.pickup(id);
    }

    @PatchMapping("/{id}/cancel")
    public TripResponse cancel(@PathVariable Long id) {
        return tripService.cancel(id);
    }

    @PatchMapping("/{id}/complete")
    public TripResponse complete(@PathVariable Long id) {
        return tripService.complete(id);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        tripService.delete(id);
        return "Đã xóa chuyến";
    }
}

