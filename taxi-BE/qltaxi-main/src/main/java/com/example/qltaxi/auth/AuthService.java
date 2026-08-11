package com.example.qltaxi.auth;

import com.example.qltaxi.dto.LoginRequest;
import com.example.qltaxi.dto.LoginResponse;
import com.example.qltaxi.dto.RegisterRequest;
import com.example.qltaxi.user.Role;
import com.example.qltaxi.user.User;
import com.example.qltaxi.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.qltaxi.customer.*;
import com.example.qltaxi.driver.*;
import com.example.qltaxi.dto.RegisterResponse;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // ================= LOGIN =================
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Sai mật khẩu");
        }

        String token = jwtUtil.generateToken(user);

        return new LoginResponse(token, user.getRole().name());
    }

    // ================= REGISTER =================
    public RegisterResponse register(RegisterRequest request) {

        //  FIX 1: check trùng username
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username đã tồn tại");
        }

        // 1. tạo user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());

        Role role = request.getRole() != null ? request.getRole() : Role.CUSTOMER;
        user.setRole(role);

        User savedUser = userRepository.save(user);

        // 2. tạo customer
        if (role == Role.CUSTOMER) {
            Customer customer = new Customer();
            customer.setUser(savedUser); // 🔥 QUAN TRỌNG
            customer.setFullName(request.getFullName());
            customer.setEmail(request.getEmail());

            customerRepository.save(customer);
        }

        // 3. tạo driver
        if (role == Role.DRIVER) {
            Driver driver = new Driver();
            driver.setUser(savedUser); // 🔥 QUAN TRỌNG

            // 🔥 FIX 2: set mặc định
            driver.setStatus(DriverStatus.OFFLINE);

            driverRepository.save(driver);
        }

        // 4. response
        RegisterResponse res = new RegisterResponse();
        res.setUsername(savedUser.getUsername());
        res.setPhone(savedUser.getPhone());
        res.setRole(savedUser.getRole().name());
        res.setFullName(request.getFullName());
        res.setEmail(request.getEmail());

        return res;
    }
}