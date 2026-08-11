package com.example.qltaxi.driverwallet;

import com.example.qltaxi.driver.Driver;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.qltaxi.common.util.SecurityUtil;
import com.example.qltaxi.driver.DriverRepository;
import com.example.qltaxi.driverwallet.repositoty.DriverWalletRepository;
import com.example.qltaxi.driverwallet.repositoty.TopupRequestRepository;
import com.example.qltaxi.driverwallet.repositoty.WalletTransactionRepository;
import com.example.qltaxi.dto.Request.TopupRequest;
import com.example.qltaxi.payment.PaymentStatus;
@Service
public class WalletService {
    @Autowired
private DriverWalletRepository walletRepository;
    @Autowired
private TopupRequestRepository topupRequestRepository;
   @Autowired
private DriverRepository driverRepository;

@Autowired
private WalletTransactionRepository walletTransactionRepository;

    public List<WalletTransaction> getTransactions() {
        String username = SecurityUtil.getCurrentUsername();

        Driver driver = driverRepository
                .findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

       return walletTransactionRepository
        .findByDriverIdOrderByCreatedAtDesc(driver.getId());
    }

    //nap tien vao vi
    public String createTopup(Double amount) {

    String username = SecurityUtil.getCurrentUsername();

    Driver driver = driverRepository
            .findByUserUsername(username)
            .orElseThrow();

    TopupRequest request = new TopupRequest();

    request.setAmount(amount);
    request.setStatus(PaymentStatus.PENDING);
    request.setCreatedAt(LocalDateTime.now());

    request.setTransactionCode(UUID.randomUUID().toString());

    request.setDriver(driver);

    topupRequestRepository.save(request);

    return "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?txnRef="
            + request.getTransactionCode();
}
 public DriverWallet getWallet() {

    String username = SecurityUtil.getCurrentUsername();

    Driver driver = driverRepository
            .findByUserUsername(username)
            .orElseThrow(() -> new RuntimeException("Driver not found"));

    return walletRepository
            .findByDriverId(driver.getId())
            .orElseGet(() -> {

                DriverWallet wallet = new DriverWallet();

                wallet.setDriver(driver);
                wallet.setBalance(0.0);

                return walletRepository.save(wallet);
            });
}
}