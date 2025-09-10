package com.sdkjdx.sk530_backend.controller;

import com.sdkjdx.sk530_backend.dto.CommentRequest;
import com.sdkjdx.sk530_backend.dto.CommentResponse;
import com.sdkjdx.sk530_backend.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // 创建评论 (需要登录)
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentResponse> createComment(@Valid @RequestBody CommentRequest commentRequest,
                                                         @AuthenticationPrincipal UserDetails userDetails) {
        CommentResponse createdComment = commentService.createComment(commentRequest, userDetails.getUsername());
        return new ResponseEntity<>(createdComment, HttpStatus.CREATED);
    }

    // 获取某篇文章下的所有评论 (公开访问)
    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentResponse>> getCommentsByPostId(@PathVariable Long postId) {
        List<CommentResponse> comments = commentService.getCommentsByPostId(postId);
        return ResponseEntity.ok(comments);
    }

    // 删除评论 (需要登录)
    @DeleteMapping("/{commentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId,
                                              @AuthenticationPrincipal UserDetails userDetails) {
        commentService.deleteComment(commentId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
