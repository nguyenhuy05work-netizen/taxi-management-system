package com.example.qltaxi.trip.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.qltaxi.driver.Driver;
import com.example.qltaxi.driver.DriverRepository;
import com.example.qltaxi.driver.DriverStatus;
import com.example.qltaxi.trip.Trip;
import com.example.qltaxi.trip.TripStatus;

import java.util.List;

@Service
public class DispatchService {

    @Autowired
    private DriverRepository driverRepository;

    public Driver findNearestDriver(Double pickupLat, Double pickupLng) {

    List<Driver> drivers = driverRepository.findByStatus(DriverStatus.ONLINE);

    Driver nearest = null;
    double minDistance = Double.MAX_VALUE;

    for (Driver d : drivers) {

        if (d.getLatitude() == null || d.getLongitude() == null) continue;

        double distance = calculateDistance(
                pickupLat, pickupLng,
                d.getLatitude(), d.getLongitude()
        );

        if (distance < minDistance) {
            minDistance = distance;
            nearest = d;
        }
    }

    return nearest;
}

public Driver findNearestDriverExclude(
        Double pickupLat,
        Double pickupLng,
        List<Long> excludedIds
) {

    List<Driver> drivers = driverRepository.findByStatus(DriverStatus.ONLINE);

    Driver nearest = null;
    double minDistance = Double.MAX_VALUE;

    for (Driver d : drivers) {

        if (excludedIds.contains(d.getId())) continue;

        if (d.getLatitude() == null || d.getLongitude() == null) continue;

        double distance = calculateDistance(
                pickupLat, pickupLng,
                d.getLatitude(), d.getLongitude()
        );

        if (distance < minDistance) {
            minDistance = distance;
            nearest = d;
        }
    }

    return nearest;
}

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }
}