package com.sdkjdx.sk530_backend.repository;

import com.sdkjdx.sk530_backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    /**
     * 检查是否存在指定名称的分类
     * @param name 分类名称
     * @return 如果存在则返回 true，否则返回 false
     */
    boolean existsByName(String name);

    /**
     * 根据名称查找分类
     * @param name 分类名称
     * @return Optional<Category>
     */
    Optional<Category> findByName(String name);
}
