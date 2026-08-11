package com.example.qltaxi.driverwallet.repositoty;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.qltaxi.driverwallet.DriverWallet;

public interface DriverWalletRepository extends JpaRepository<DriverWallet, Long> {
    Optional<DriverWallet> findByDriverId(Long driverId);
}