package com.sdkjdx.sk530_backend.service.impl;

import com.sdkjdx.sk530_backend.dto.AnnouncementCreateRequest;
import com.sdkjdx.sk530_backend.dto.AnnouncementResponse;
import com.sdkjdx.sk530_backend.dto.AnnouncementUpdateRequest;
import com.sdkjdx.sk530_backend.entity.Announcement;
import com.sdkjdx.sk530_backend.entity.AnnouncementAttachment;
import com.sdkjdx.sk530_backend.entity.User;
import com.sdkjdx.sk530_backend.exception.ResourceNotFoundException;
import com.sdkjdx.sk530_backend.repository.AnnouncementAttachmentRepository;
import com.sdkjdx.sk530_backend.repository.AnnouncementRepository;
import com.sdkjdx.sk530_backend.repository.UserRepository;
import com.sdkjdx.sk530_backend.service.AnnouncementService;
import com.sdkjdx.sk530_backend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final AnnouncementAttachmentRepository attachmentRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public AnnouncementResponse createAnnouncement(AnnouncementCreateRequest request, MultipartFile[] files, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setType(request.getType());
        announcement.setStatus(request.getStatus());
        announcement.setPublishTime(request.getPublishTime());
        announcement.setExpireTime(request.getExpireTime());
        announcement.setSticky(request.getSticky());
        announcement.setCreatedBy(user.getId());
        announcement.setCreator(user); // 直接设置关联对象

        // 在保存前处理附件
        if (files != null) {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    announcement.addAttachment(createAttachment(file, announcement));
                }
            }
        }

        // 一次性保存 announcement 及其所有级联的 attachments
        Announcement savedAnnouncement = announcementRepository.save(announcement);

        return convertToResponse(savedAnnouncement);
    }


    @Override
    @Transactional
    public AnnouncementResponse updateAnnouncement(Long id, AnnouncementUpdateRequest request, MultipartFile[] newFiles) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement", "id", id));

        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setType(request.getType());
        announcement.setStatus(request.getStatus());
        announcement.setPublishTime(request.getPublishTime());
        announcement.setExpireTime(request.getExpireTime());
        announcement.setSticky(request.getSticky());

        updateAttachments(announcement, request.getRetainedAttachmentIds(), newFiles);

        announcement = announcementRepository.save(announcement);
        return convertToResponse(announcement);
    }

    @Override
    @Transactional
    public void deleteAnnouncement(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement", "id", id));

        // 1. 先删除物理文件
        announcement.getAttachments().forEach(attachment -> fileStorageService.delete(attachment.getFilePath()));
        // 2. 再删除数据库记录 (通过级联自动完成)
        announcementRepository.delete(announcement);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AnnouncementResponse> getPublishedAnnouncements(Pageable pageable) {
        return announcementRepository.findPublishedAnnouncements(LocalDateTime.now(), pageable)
                .map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AnnouncementResponse getAnnouncementById(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement", "id", id));
        return convertToResponse(announcement);
    }

    @Override
    @Transactional
    public void incrementDownloadCount(Long attachmentId) {
        attachmentRepository.incrementDownloadCount(attachmentId);
    }

    private void updateAttachments(Announcement announcement, List<Long> retainedIds, MultipartFile[] newFiles) {
        retainedIds = retainedIds == null ? Collections.emptyList() : retainedIds;

        // 找出要删除的附件
        List<AnnouncementAttachment> toDelete = attachmentRepository.findByAnnouncementAndIdNotIn(announcement, retainedIds);

        // 先删除物理文件，再从数据库中移除
        for (AnnouncementAttachment attachment : toDelete) {
            fileStorageService.delete(attachment.getFilePath());
            announcement.removeAttachment(attachment);
        }

        if (newFiles != null) {
            for (MultipartFile file : newFiles) {
                announcement.addAttachment(createAttachment(file, announcement));
            }
        }
    }

    private AnnouncementAttachment createAttachment(MultipartFile file, Announcement announcement) {
        // 从SecurityContext获取当前用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        String storedFilename = fileStorageService.store(file, username);
        AnnouncementAttachment attachment = new AnnouncementAttachment();
        attachment.setAnnouncement(announcement);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFilePath(storedFilename);
        attachment.setFileSize(file.getSize());
        attachment.setFileType(file.getContentType());
        return attachment;
    }

    private AnnouncementResponse convertToResponse(Announcement announcement) {
        AnnouncementResponse response = new AnnouncementResponse();
        response.setId(announcement.getId());
        response.setTitle(announcement.getTitle());
        response.setContent(announcement.getContent());
        response.setType(announcement.getType());
        response.setStatus(announcement.getStatus());
        response.setPublishTime(announcement.getPublishTime());
        response.setExpireTime(announcement.getExpireTime());
        response.setSticky(announcement.getSticky());
        response.setCreatedAt(announcement.getCreatedAt());
        response.setUpdatedAt(announcement.getUpdatedAt());

        if (announcement.getCreator() != null) {
            response.setCreatorName(announcement.getCreator().getUsername());
        } else if (announcement.getCreatedBy() != null) {
            userRepository.findById(announcement.getCreatedBy())
                    .ifPresent(user -> response.setCreatorName(user.getUsername()));
        }

        if (announcement.getAttachments() != null) {
            response.setAttachments(announcement.getAttachments().stream()
                    .map(this::convertAttachmentToResponse)
                    .collect(Collectors.toList()));
        }

        return response;
    }

    private AnnouncementResponse.AttachmentResponse convertAttachmentToResponse(AnnouncementAttachment attachment) {
        AnnouncementResponse.AttachmentResponse attResponse = new AnnouncementResponse.AttachmentResponse();
        attResponse.setId(attachment.getId());
        attResponse.setFileName(attachment.getFileName());
        attResponse.setFileSize(attachment.getFileSize());
        attResponse.setFileType(attachment.getFileType());
        attResponse.setDownloadCount(attachment.getDownloadCount());
        return attResponse;
    }
}
