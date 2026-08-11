package com.example.qltaxi.driver;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.example.qltaxi.user.User;


public interface DriverRepository extends JpaRepository<Driver, Long> {

    Optional<Driver> findByUser(User user);

    Optional<Driver> findByUserUsername(String username);
    List<Driver> findByStatus(DriverStatus status);

}