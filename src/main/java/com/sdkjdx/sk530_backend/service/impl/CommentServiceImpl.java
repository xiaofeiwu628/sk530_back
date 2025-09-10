package com.sdkjdx.sk530_backend.service.impl;

import com.sdkjdx.sk530_backend.dto.CommentRequest;
import com.sdkjdx.sk530_backend.dto.CommentResponse;
import com.sdkjdx.sk530_backend.entity.Comment;
import com.sdkjdx.sk530_backend.entity.Post;
import com.sdkjdx.sk530_backend.entity.User;
import com.sdkjdx.sk530_backend.exception.ResourceNotFoundException;
import com.sdkjdx.sk530_backend.repository.CommentRepository;
import com.sdkjdx.sk530_backend.repository.PostRepository;
import com.sdkjdx.sk530_backend.repository.UserRepository;
import com.sdkjdx.sk530_backend.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CommentResponse createComment(CommentRequest commentRequest, String username) {
        Post post = postRepository.findById(commentRequest.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", commentRequest.getPostId()));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setContent(commentRequest.getContent());

        if (commentRequest.getParentId() != null) {
            Comment parentComment = commentRepository.findById(commentRequest.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent Comment", "id", commentRequest.getParentId()));
            comment.setParent(parentComment);
        }

        Comment savedComment = commentRepository.save(comment);
        return mapToResponse(savedComment);
    }

    @Override
    public List<CommentResponse> getCommentsByPostId(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post", "id", postId);
        }
        List<Comment> topLevelComments = commentRepository.findByPostIdAndParentIsNull(postId);
        return topLevelComments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, String username) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        // 权限检查：评论作者、文章作者 或 管理员可以删除
        boolean isCommentAuthor = comment.getUser().getId().equals(currentUser.getId());
        boolean isPostOwner = comment.getPost().getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole().equals("ROLE_ADMIN");

        if (!isCommentAuthor && !isPostOwner && !isAdmin) {
            throw new AccessDeniedException("您没有权限删除此评论");
        }

        commentRepository.delete(comment);
    }

    // 辅助方法：将 Comment 实体递归映射到 CommentResponse DTO
    private CommentResponse mapToResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .author(CommentResponse.UserInfo.builder()
                        .id(comment.getUser().getId())
                        .username(comment.getUser().getUsername())
                        .avatar(comment.getUser().getAvatar())
                        .build())
                .replies(comment.getReplies().stream()
                        .map(this::mapToResponse)
                        .collect(Collectors.toList()))
                .build();
    }
}
