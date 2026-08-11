package com.example.qltaxi.driverwallet.repositoty;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.qltaxi.driverwallet.WalletTransaction;

public interface WalletTransactionRepository 
        extends JpaRepository<WalletTransaction, Long> {

   List<WalletTransaction>
findByDriverIdOrderByCreatedAtDesc(Long driverId);

   List<WalletTransaction> findByDriverId(Long driverId);
}