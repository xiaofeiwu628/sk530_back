package com.sdkjdx.sk530_backend.dto;

import com.sdkjdx.sk530_backend.entity.Announcement;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AnnouncementResponse {
    private Long id;
    private String title;
    private String content;
    private Announcement.AnnouncementType type;
    private Announcement.AnnouncementStatus status;
    private LocalDateTime publishTime;
    private LocalDateTime expireTime;
    private Boolean sticky;
    private String creatorName;
    private List<AttachmentResponse> attachments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    public static class AttachmentResponse {
        private Long id;
        private String fileName;
        private Long fileSize;
        private String fileType;
        private Integer downloadCount;
    }
}
