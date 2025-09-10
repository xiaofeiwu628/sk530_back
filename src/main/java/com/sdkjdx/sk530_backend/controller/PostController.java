package com.sdkjdx.sk530_backend.controller;

import com.sdkjdx.sk530_backend.dto.PostDto;
import com.sdkjdx.sk530_backend.dto.PostResponse;
import com.sdkjdx.sk530_backend.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // 导入
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    @PreAuthorize("isAuthenticated()") // 明确要求登录
    public ResponseEntity<PostResponse> createPost(@RequestBody PostDto postDto, @AuthenticationPrincipal UserDetails userDetails) {
        PostResponse createdPost = postService.createPost(postDto, userDetails.getUsername());
        return new ResponseEntity<>(createdPost, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long id) {
        PostResponse post = postService.getPostById(id);
        return ResponseEntity.ok(post);
    }

    @GetMapping
    public ResponseEntity<Page<PostResponse>> getAllPosts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String tagName,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        Page<PostResponse> posts = postService.getAllPublishedPosts(categoryId, tagName, keyword, pageable);
        return ResponseEntity.ok(posts);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()") // 明确要求登录
    public ResponseEntity<PostResponse> updatePost(@PathVariable Long id, @RequestBody PostDto postDto, @AuthenticationPrincipal UserDetails userDetails) {
        PostResponse updatedPost = postService.updatePost(id, postDto, userDetails.getUsername());
        return ResponseEntity.ok(updatedPost);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()") // 明确要求登录
    public ResponseEntity<Void> deletePost(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        postService.deletePost(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
