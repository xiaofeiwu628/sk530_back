package com.sdkjdx.sk530_backend.controller;

import com.sdkjdx.sk530_backend.annotation.RequireRole;
import com.sdkjdx.sk530_backend.dto.AnnouncementCreateRequest;
import com.sdkjdx.sk530_backend.dto.AnnouncementResponse;
import com.sdkjdx.sk530_backend.dto.AnnouncementUpdateRequest;
import com.sdkjdx.sk530_backend.entity.AnnouncementAttachment;
import com.sdkjdx.sk530_backend.exception.ResourceNotFoundException;
import com.sdkjdx.sk530_backend.repository.AnnouncementAttachmentRepository;
import com.sdkjdx.sk530_backend.service.AnnouncementService;
import com.sdkjdx.sk530_backend.service.FileStorageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final FileStorageService fileStorageService;
    private final AnnouncementAttachmentRepository attachmentRepository;

    // 创建通知 (仅管理员)
    @PostMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @RequireRole("ROLE_ADMIN")
    public ResponseEntity<AnnouncementResponse> createAnnouncement(
            @Valid @RequestPart("request") AnnouncementCreateRequest request,
            @RequestPart(value = "files", required = false) MultipartFile[] files,
            Principal principal) {
        AnnouncementResponse response = announcementService.createAnnouncement(request, files, principal.getName());
        return ResponseEntity.ok(response);
    }

    // 更新通知 (仅管理员)
    @PutMapping(value = "/{id}", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @RequireRole("ROLE_ADMIN")
    public ResponseEntity<AnnouncementResponse> updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestPart("request") AnnouncementUpdateRequest request,
            @RequestPart(value = "files", required = false) MultipartFile[] files) { // 参数名改为 files
        AnnouncementResponse response = announcementService.updateAnnouncement(id, request, files);
        return ResponseEntity.ok(response);
    }

    // 删除通知 (仅管理员)
    @DeleteMapping("/{id}")
    @RequireRole("ROLE_ADMIN")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.noContent().build();
    }

    // 获取已发布的通知列表 (公开)
    @GetMapping
    public ResponseEntity<Page<AnnouncementResponse>> getAnnouncements(Pageable pageable) {
        Page<AnnouncementResponse> announcements = announcementService.getPublishedAnnouncements(pageable);
        return ResponseEntity.ok(announcements);
    }

    // 获取指定通知详情 (公开)
    @GetMapping("/{id}")
    public ResponseEntity<AnnouncementResponse> getAnnouncement(@PathVariable Long id) {
        AnnouncementResponse announcement = announcementService.getAnnouncementById(id);
        return ResponseEntity.ok(announcement);
    }

    // 下载附件 (公开)
    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long attachmentId, HttpServletRequest request) {
        AnnouncementAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment", "id", attachmentId));

        // 增加下载计数
        announcementService.incrementDownloadCount(attachmentId);

        Resource resource = fileStorageService.loadAsResource(attachment.getFilePath());

        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ex) {
            // fallback
        }
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        String encodedFilename = URLEncoder.encode(attachment.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFilename + "\"")
                .body(resource);
    }
}
