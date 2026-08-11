package com.example.qltaxi.driverwallet.repositoty;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.qltaxi.dto.Request.TopupRequest;


public interface TopupRequestRepository
        extends JpaRepository<TopupRequest, Long> {

    Optional<TopupRequest> findByTransactionCode(String transactionCode);
}