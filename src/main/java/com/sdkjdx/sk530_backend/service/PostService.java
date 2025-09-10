package com.sdkjdx.sk530_backend.service;

import com.sdkjdx.sk530_backend.dto.PostDto;
import com.sdkjdx.sk530_backend.dto.PostResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostService {

    /**
     * 创建新文章
     * @param postDto 文章数据
     * @param username 作者用户名
     * @return 创建后的文章详情
     */
    PostResponse createPost(PostDto postDto, String username);

    /**
     * 根据ID获取文章详情
     * @param id 文章ID
     * @return 文章详情
     */
    PostResponse getPostById(Long id);

    /**
     * 分页、筛选、搜索获取已发布的文章列表
     * @param categoryId 分类ID (可选)
     * @param tagName 标签名 (可选)
     * @param keyword 搜索关键词 (可选, 搜索标题)
     * @param pageable 分页参数
     * @return 文章分页结果
     */
    Page<PostResponse> getAllPublishedPosts(Long categoryId, String tagName, String keyword, Pageable pageable);

    /**
     * 更新文章
     * @param id 文章ID
     * @param postDto 更新数据
     * @param username 当前操作的用户名
     * @return 更新后的文章详情
     */
    PostResponse updatePost(Long id, PostDto postDto, String username);

    /**
     * 删除文章
     * @param id 文章ID
     * @param username 当前操作的用户名
     */
    void deletePost(Long id, String username);
}