package com.example.qltaxi.customer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.qltaxi.common.util.SecurityUtil;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/me")
    public Customer getMe() {
        String username = SecurityUtil.getCurrentUsername();
        return customerService.getByUsername(username);
    }
}
