package com.sdkjdx.sk530_backend.controller;

import com.sdkjdx.sk530_backend.dto.TagDto;
import com.sdkjdx.sk530_backend.entity.Tag;
import com.sdkjdx.sk530_backend.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    // 获取所有标签 (公开访问)
    @GetMapping
    public ResponseEntity<List<Tag>> getAllTags() {
        return ResponseEntity.ok(tagService.getAllTags());
    }

    // 创建新标签 (仅限管理员)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tag> createTag(@Valid @RequestBody TagDto tagDto) {
        Tag newTag = tagService.createTag(tagDto);
        return new ResponseEntity<>(newTag, HttpStatus.CREATED);
    }

    // 更新标签 (仅限管理员)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tag> updateTag(@PathVariable Long id, @Valid @RequestBody TagDto tagDto) {
        Tag updatedTag = tagService.updateTag(id, tagDto);
        return ResponseEntity.ok(updatedTag);
    }

    // 删除标签 (仅限管理员)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }
}
