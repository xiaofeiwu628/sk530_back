package com.sdkjdx.sk530_backend.controller;

import com.sdkjdx.sk530_backend.dto.UserInfoResponse;
import com.sdkjdx.sk530_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserInfoResponse> getCurrentUser(Principal principal) {
        // Principal对象由Spring Security在认证成功后注入
        UserInfoResponse userInfo = userService.getUserInfo(principal.getName());
        return ResponseEntity.ok(userInfo);
    }

    // TODO: 实现修改个人信息、修改密码、登出等接口
    // PUT /me
    // POST /change-password
    // POST /logout
}