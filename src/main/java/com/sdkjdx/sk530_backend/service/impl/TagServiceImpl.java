package com.sdkjdx.sk530_backend.service.impl;

import com.sdkjdx.sk530_backend.dto.TagDto;
import com.sdkjdx.sk530_backend.entity.Tag;
import com.sdkjdx.sk530_backend.exception.ConflictException;
import com.sdkjdx.sk530_backend.exception.ResourceNotFoundException;
import com.sdkjdx.sk530_backend.repository.PostRepository;
import com.sdkjdx.sk530_backend.repository.TagRepository;
import com.sdkjdx.sk530_backend.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final PostRepository postRepository;

    @Override
    public Tag createTag(TagDto tagDto) {
        if (tagRepository.existsByName(tagDto.getName())) {
            throw new ConflictException("标签名称 '" + tagDto.getName() + "' 已存在");
        }
        Tag tag = new Tag(tagDto.getName());
        return tagRepository.save(tag);
    }

    @Override
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    @Override
    public Tag updateTag(Long id, TagDto tagDto) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));

        // 检查新名称是否与其他标签冲突
        tagRepository.findByName(tagDto.getName()).ifPresent(existingTag -> {
            if (!existingTag.getId().equals(id)) {
                throw new ConflictException("标签名称 '" + tagDto.getName() + "' 已存在");
            }
        });

        tag.setName(tagDto.getName());
        return tagRepository.save(tag);
    }

    @Override
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));

        // 安全检查：如果标签仍被任何文章使用，则禁止删除
        if (postRepository.existsByTagsContains(tag)) {
            throw new ConflictException("无法删除标签 '" + tag.getName() + "'，因为它仍被文章使用");
        }

        tagRepository.delete(tag);
    }
}
