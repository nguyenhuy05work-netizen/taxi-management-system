package com.example.qltaxi.customer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Customer getByUsername(String username) {
        return customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy customer"));
    }
}
