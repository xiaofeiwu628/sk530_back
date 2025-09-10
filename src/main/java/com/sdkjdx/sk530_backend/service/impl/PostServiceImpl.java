package com.sdkjdx.sk530_backend.service.impl;

import com.sdkjdx.sk530_backend.dto.PostDto;
import com.sdkjdx.sk530_backend.dto.PostResponse;
import com.sdkjdx.sk530_backend.entity.*;
import com.sdkjdx.sk530_backend.exception.ResourceNotFoundException;
import com.sdkjdx.sk530_backend.repository.*;
import com.sdkjdx.sk530_backend.service.PostService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    private final Parser markdownParser = Parser.builder().build();
    private final HtmlRenderer htmlRenderer = HtmlRenderer.builder().build();

    @Override
    @Transactional
    public PostResponse createPost(PostDto postDto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        Category category = categoryRepository.findById(postDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", postDto.getCategoryId()));

        Post post = new Post();
        post.setTitle(postDto.getTitle());
        post.setContentMd(postDto.getContentMd());
        post.setContentHtml(convertMdToHtml(postDto.getContentMd()));
        post.setStatus(postDto.getStatus());
        post.setUser(user);
        post.setCategory(category);
        post.setTags(findAndValidateTags(postDto.getTagNames()));

        Post savedPost = postRepository.save(post);
        return mapToResponse(savedPost);
    }

    @Override
    public PostResponse getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));
        return mapToResponse(post);
    }

    @Override
    public Page<PostResponse> getAllPublishedPosts(Long categoryId, String tagName, String keyword, Pageable pageable) {
        // 使用 Specification 构建动态查询
        Specification<Post> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // 仅查询已发布的文章
            predicates.add(cb.equal(root.get("status"), "PUBLISHED"));

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (StringUtils.hasText(tagName)) {
                Join<Post, Tag> tagJoin = root.join("tags");
                predicates.add(cb.equal(tagJoin.get("name"), tagName));
            }
            if (StringUtils.hasText(keyword)) {
                predicates.add(cb.like(root.get("title"), "%" + keyword + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Post> postPage = postRepository.findAll(spec, pageable);
        return postPage.map(this::mapToResponse);
    }

    @Override
    @Transactional
    public PostResponse updatePost(Long id, PostDto postDto, String username) {
        // 1. 查找当前用户和目标文章
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));

        // 权限检查：操作者是文章作者 或 操作者是管理员
        boolean isOwner = post.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole().equals("ROLE_ADMIN");

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("您没有权限修改此文章");
        }
        // 3. 执行更新逻辑
        Category category = categoryRepository.findById(postDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", postDto.getCategoryId()));

        post.setTitle(postDto.getTitle());
        post.setContentMd(postDto.getContentMd());
        post.setContentHtml(convertMdToHtml(postDto.getContentMd()));
        post.setStatus(postDto.getStatus());
        post.setCategory(category);
        post.setTags(findAndValidateTags(postDto.getTagNames()));

        Post updatedPost = postRepository.save(post);
        return mapToResponse(updatedPost);
    }

    @Override
    @Transactional
    public void deletePost(Long id, String username) {
        // 1. 查找当前用户和目标文章
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));

        // 2. 关键：验证所有权，比较用户ID
        // 也可以在这里添加管理员角色的判断逻辑
        // 权限检查：操作者是文章作者 或 操作者是管理员
        boolean isOwner = post.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole().equals("ROLE_ADMIN");

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("您没有权限删除此文章");
        }
        // 3. 执行删除
        postRepository.delete(post);
    }

    // --- Helper Methods ---

    private String convertMdToHtml(String markdown) {
        if (markdown == null) {
            return "";
        }
        Node document = markdownParser.parse(markdown);
        return htmlRenderer.render(document);
    }

    // 将 getOrCreateTags 方法重命名并修改逻辑
    private Set<Tag> findAndValidateTags(Set<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        if (tagNames != null && !tagNames.isEmpty()) {
            for (String name : tagNames) {
                // 从数据库查找标签，如果找不到则抛出异常
                Tag tag = tagRepository.findByName(name)
                        .orElseThrow(() -> new ResourceNotFoundException("Tag", "name", name));
                tags.add(tag);
            }
        }
        return tags;
    }

    private PostResponse mapToResponse(Post post) {
        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .contentHtml(post.getContentHtml())
                .authorUsername(post.getUser().getUsername())
                .categoryName(post.getCategory().getName())
                .tags(post.getTags().stream().map(Tag::getName).collect(Collectors.toSet()))
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}
