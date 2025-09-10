package com.sdkjdx.sk530_backend.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentResponse {
    private Long id;
    private String content;
    private LocalDateTime createdAt;
    private UserInfo author;
    private List<CommentResponse> replies;

    @Data
    @Builder
    public static class UserInfo {
        private Long id;
        private String username;
        private String avatar;
    }
}
