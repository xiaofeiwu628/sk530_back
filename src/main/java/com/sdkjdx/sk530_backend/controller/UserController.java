package com.sdkjdx.sk530_backend.controller;

import com.sdkjdx.sk530_backend.dto.ChangePasswordRequest;
import com.sdkjdx.sk530_backend.dto.UserInfoResponse;
import com.sdkjdx.sk530_backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/users") // 建议将路径改为复数形式 /api/users
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // 获取当前登录用户的信息
    @GetMapping("/me")
    public ResponseEntity<UserInfoResponse> getCurrentUser(Principal principal) {
        UserInfoResponse userInfo = userService.getUserInfo(principal.getName());
        return ResponseEntity.ok(userInfo);
    }
    @GetMapping("/current")
    public ResponseEntity<UserInfoResponse> getCurrentUserInfo(Principal principal) {
        UserInfoResponse userInfo = userService.getUserInfo(principal.getName());
        return ResponseEntity.ok(userInfo);
    }
    // --- 以下为管理员专用接口 ---

    // 获取所有用户列表 (仅限管理员)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserInfoResponse>> getAllUsers() {
        List<UserInfoResponse> users = userService.getAllUsers(); // 需在 Service 中实现此方法
        return ResponseEntity.ok(users);
    }

    // 获取指定用户的信息 (仅限管理员)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserInfoResponse> getUserById(@PathVariable Long id) {
        UserInfoResponse userInfo = userService.getUserInfoById(id); // 需在 Service 中实现此方法
        return ResponseEntity.ok(userInfo);
    }

    // 还可以添加修改用户角色、删除用户等接口，并同样用 @PreAuthorize("hasRole('ADMIN')") 保护
    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Principal principal) {

        userService.changePassword(principal.getName(), request);
        return ResponseEntity.ok("密码修改成功");
    }
}
