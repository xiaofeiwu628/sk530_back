package com.sdkjdx.sk530_backend.repository;

import com.sdkjdx.sk530_backend.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * 查找指定文章下的所有顶级评论（按创建时间升序）
     * @param postId 文章ID
     * @return 顶级评论列表
     */
    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId AND c.parent IS NULL ORDER BY c.createdAt ASC")
    List<Comment> findByPostIdAndParentIsNull(Long postId);
}
