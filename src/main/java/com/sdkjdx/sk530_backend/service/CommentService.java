package com.sdkjdx.sk530_backend.service;

import com.sdkjdx.sk530_backend.dto.CommentRequest;
import com.sdkjdx.sk530_backend.dto.CommentResponse;

import java.util.List;

public interface CommentService {
    CommentResponse createComment(CommentRequest commentRequest, String username);
    List<CommentResponse> getCommentsByPostId(Long postId);
    void deleteComment(Long commentId, String username);
}
