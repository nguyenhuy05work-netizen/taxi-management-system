package com.example.qltaxi.driverwallet;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.qltaxi.dto.Request.TopupRequest;

import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/driver/wallet")


public class WalletController {
@Autowired private WalletService walletService;

     @GetMapping("/transactions")
    public List<WalletTransaction> getTransactions() {
        return walletService.getTransactions();
    }
    @PostMapping("/topup")
    public String topup(@RequestBody TopupRequest request) {
        return walletService.createTopup(request.getAmount());
    }

    //api get wallet 
    @GetMapping
    public DriverWallet getWallet() {
        return walletService.getWallet();
    }

}
