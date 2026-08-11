package com.example.qltaxi.trip.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.qltaxi.trip.Trip;
import com.example.qltaxi.trip.TripStatus;
import com.example.qltaxi.trip.repository.TripRepository;

@Service
public class TripScheduler {

    @Autowired
    private TripRepository tripRepository;

    @Scheduled(fixedRate = 30000)
    public void cancelExpiredTrips() {

        List<Trip> trips = tripRepository.findByStatus(TripStatus.PENDING);

        for (Trip trip : trips) {

            if (trip.getCreatedAt()
                    .plusMinutes(10)
                    .isBefore(LocalDateTime.now())) {

                trip.setStatus(TripStatus.CANCELLED);
                tripRepository.save(trip);
            }
        }
    }
}
