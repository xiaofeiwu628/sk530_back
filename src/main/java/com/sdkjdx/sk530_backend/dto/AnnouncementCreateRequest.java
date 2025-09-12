package com.sdkjdx.sk530_backend.dto;

import com.sdkjdx.sk530_backend.entity.Announcement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnouncementCreateRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    @NotNull(message = "通知类型不能为空")
    private Announcement.AnnouncementType type;

    private Announcement.AnnouncementStatus status = Announcement.AnnouncementStatus.PUBLISHED;

    private LocalDateTime publishTime;

    private LocalDateTime expireTime;

    private Boolean sticky = false;
}
