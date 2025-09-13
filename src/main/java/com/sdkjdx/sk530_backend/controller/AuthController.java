package com.sdkjdx.sk530_backend.controller;

import com.sdkjdx.sk530_backend.dto.LoginRequest;
import com.sdkjdx.sk530_backend.dto.LoginResponse;
import com.sdkjdx.sk530_backend.dto.RegisterRequest;
import com.sdkjdx.sk530_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

//    @PostMapping("/register")
//    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
//        userService.register(registerRequest);
//        return ResponseEntity.ok("User registered successfully!");
//    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@RequestBody LoginRequest loginRequest) {
        LoginResponse loginResponse = userService.login(loginRequest);
        return ResponseEntity.ok(loginResponse);
    }
}