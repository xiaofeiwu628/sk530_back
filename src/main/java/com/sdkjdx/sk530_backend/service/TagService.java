package com.sdkjdx.sk530_backend.service;

import com.sdkjdx.sk530_backend.dto.TagDto;
import com.sdkjdx.sk530_backend.entity.Tag;

import java.util.List;

public interface TagService {

    /**
     * 创建新标签 (仅限管理员)
     */
    Tag createTag(TagDto tagDto);

    /**
     * 获取所有标签列表 (公开)
     */
    List<Tag> getAllTags();

    /**
     * 更新标签 (仅限管理员)
     */
    Tag updateTag(Long id, TagDto tagDto);

    /**
     * 删除标签 (仅限管理员)
     */
    void deleteTag(Long id);
}
