package com.example.qltaxi.trip.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.qltaxi.trip.Trip;
import com.example.qltaxi.trip.TripStatus;

public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findTop5ByOrderByCreatedAtDesc();

    List<Trip> findTop10ByOrderByCreatedAtDesc();

    List<Trip> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);

    long countByStatusIn(Collection<TripStatus> statuses);

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            LocalDateTime start, LocalDateTime end);

    List<Trip> findByStatus(TripStatus status);

    List<Trip> findByDriverUserUsernameAndStatusIn(String username, List<TripStatus> statuses);

    List<Trip> findByCustomerUserUsernameAndStatusIn(String username, List<TripStatus> statuses);

    List<Trip> findByStatusAndDriverIsNull(TripStatus status);
}
