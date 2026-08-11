package com.example.qltaxi.auth;

import com.example.qltaxi.dto.LoginRequest;
import com.example.qltaxi.dto.LoginResponse;
import com.example.qltaxi.dto.RegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.qltaxi.dto.RegisterResponse;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
public RegisterResponse register(@RequestBody RegisterRequest request) {
    return authService.register(request);

    }
}
