package com.sdkjdx.sk530_backend.service;

import com.sdkjdx.sk530_backend.dto.LoginRequest;
import com.sdkjdx.sk530_backend.dto.LoginResponse;
import com.sdkjdx.sk530_backend.dto.RegisterRequest;
import com.sdkjdx.sk530_backend.dto.UserInfoResponse;

public interface UserService {
    void register(RegisterRequest registerRequest);
    LoginResponse login(LoginRequest loginRequest);
    UserInfoResponse getUserInfo(String username);
}