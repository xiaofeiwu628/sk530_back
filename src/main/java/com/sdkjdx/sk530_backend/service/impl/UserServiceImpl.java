package com.sdkjdx.sk530_backend.service.impl;

import com.sdkjdx.sk530_backend.dto.LoginRequest;
import com.sdkjdx.sk530_backend.dto.LoginResponse;
import com.sdkjdx.sk530_backend.dto.RegisterRequest;
import com.sdkjdx.sk530_backend.dto.UserInfoResponse;
import com.sdkjdx.sk530_backend.entity.User;
import com.sdkjdx.sk530_backend.exception.ResourceNotFoundException;
import com.sdkjdx.sk530_backend.repository.UserRepository;
import com.sdkjdx.sk530_backend.service.UserService;
import com.sdkjdx.sk530_backend.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List; // 导入 List
import java.util.stream.Collectors; // 导入 Collectors
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    @Override
    public void register(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole("ROLE_USER"); // 默认角色

        userRepository.save(user);
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
        final String token = jwtUtil.generateToken(userDetails);

        return new LoginResponse(token, userDetails.getUsername());
    }

    @Override
    public UserInfoResponse getUserInfo(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return mapToUserInfoResponse(user);
    }

    // 实现 getAllUsers 方法
    @Override
    public List<UserInfoResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserInfoResponse)
                .collect(Collectors.toList());
    }

    // 实现 getUserInfoById 方法
    @Override
    public UserInfoResponse getUserInfoById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToUserInfoResponse(user);
    }

    // 抽离出一个公共的转换方法
    private UserInfoResponse mapToUserInfoResponse(User user) {
        return UserInfoResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}