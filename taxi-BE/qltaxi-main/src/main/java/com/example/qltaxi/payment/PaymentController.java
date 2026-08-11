package com.example.qltaxi.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/{tripId}/pay")
    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    public Payment pay(@PathVariable Long tripId) {
        return paymentService.pay(tripId);
    }
}
