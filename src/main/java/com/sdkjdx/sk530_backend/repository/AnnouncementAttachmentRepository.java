package com.sdkjdx.sk530_backend.repository;

import com.sdkjdx.sk530_backend.entity.Announcement;
import com.sdkjdx.sk530_backend.entity.AnnouncementAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnnouncementAttachmentRepository extends JpaRepository<AnnouncementAttachment, Long> {
    // 修改方法签名，通过 Announcement 对象查询
    List<AnnouncementAttachment> findByAnnouncementAndIdNotIn(Announcement announcement, List<Long> ids);

    // 新增：增加下载计数的更新方法
    @Modifying
    @Query("UPDATE AnnouncementAttachment a SET a.downloadCount = a.downloadCount + 1 WHERE a.id = :id")
    void incrementDownloadCount(@Param("id") Long id);
}
