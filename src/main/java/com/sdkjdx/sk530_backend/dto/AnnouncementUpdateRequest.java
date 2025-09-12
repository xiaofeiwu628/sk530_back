package com.sdkjdx.sk530_backend.dto;

import com.sdkjdx.sk530_backend.entity.Announcement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AnnouncementUpdateRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    @NotNull(message = "通知类型不能为空")
    private Announcement.AnnouncementType type;

    @NotNull(message = "状态不能为空")
    private Announcement.AnnouncementStatus status;

    private LocalDateTime publishTime;

    private LocalDateTime expireTime;

    private Boolean sticky;

    // 要保留的旧附件的ID列表
    private List<Long> retainedAttachmentIds;
}
