package com.sdkjdx.sk530_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentRequest {

    @NotNull(message = "文章ID不能为空")
    private Long postId;

    private Long parentId; // 可选，用于回复评论

    @NotBlank(message = "评论内容不能为空")
    private String content;
}
