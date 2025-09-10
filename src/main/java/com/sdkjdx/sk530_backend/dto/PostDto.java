package com.sdkjdx.sk530_backend.dto;

import lombok.Data;
import java.util.Set;

@Data
public class PostDto {
    private String title;
    private String contentMd;
    private Long categoryId;
    private Set<String> tagNames; // 使用标签名集合，方便前端传递
    private String status; // "PUBLISHED" 或 "DRAFT"
}