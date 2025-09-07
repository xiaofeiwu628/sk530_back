package com.sdkjdx.sk530_backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserInfoResponse {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String role;
}