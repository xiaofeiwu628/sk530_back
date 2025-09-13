package com.sdkjdx.sk530_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String username;
    private String role;        // 新增角色字段
    private Long expiresIn;     // 新增过期时间
}
