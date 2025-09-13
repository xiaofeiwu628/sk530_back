package com.sdkjdx.sk530_backend.service;

import com.sdkjdx.sk530_backend.dto.*;

import java.util.List;

public interface UserService {
    void register(RegisterRequest registerRequest);
    LoginResponse login(LoginRequest loginRequest);
    UserInfoResponse getUserInfo(String username);
    List<UserInfoResponse> getAllUsers();
    UserInfoResponse getUserInfoById(Long id);
    /**
     * 修改用户密码
     */
    void changePassword(String username, ChangePasswordRequest request);

}