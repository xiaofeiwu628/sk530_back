package com.sdkjdx.sk530_backend.service;

import com.sdkjdx.sk530_backend.dto.AnnouncementCreateRequest;
import com.sdkjdx.sk530_backend.dto.AnnouncementResponse;
import com.sdkjdx.sk530_backend.dto.AnnouncementUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface AnnouncementService {

    AnnouncementResponse createAnnouncement(AnnouncementCreateRequest request, MultipartFile[] files, String username);

    AnnouncementResponse updateAnnouncement(Long id, AnnouncementUpdateRequest request, MultipartFile[] newFiles);

    void deleteAnnouncement(Long id);

    Page<AnnouncementResponse> getPublishedAnnouncements(Pageable pageable);

    AnnouncementResponse getAnnouncementById(Long id);

    // 新增接口
    void incrementDownloadCount(Long attachmentId);
}
