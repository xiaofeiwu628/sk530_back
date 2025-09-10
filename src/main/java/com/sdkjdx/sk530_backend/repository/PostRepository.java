package com.sdkjdx.sk530_backend.repository;

import com.sdkjdx.sk530_backend.entity.Post;
import com.sdkjdx.sk530_backend.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
//
public interface PostRepository extends JpaRepository<Post, Long>, JpaSpecificationExecutor<Post> {
//
    boolean existsByCategoryId(Long categoryId);
    // 在 PostRepository 接口中添加
    boolean existsByTagsContains(Tag tag);

}
