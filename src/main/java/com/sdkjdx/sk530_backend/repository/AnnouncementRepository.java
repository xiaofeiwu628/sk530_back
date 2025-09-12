package com.sdkjdx.sk530_backend.repository;

import com.sdkjdx.sk530_backend.entity.Announcement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("SELECT a FROM Announcement a WHERE a.status = 'PUBLISHED' " +
            "AND (a.expireTime IS NULL OR a.expireTime > :now) " +
            "ORDER BY a.sticky DESC, a.publishTime DESC")
    Page<Announcement> findPublishedAnnouncements(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.status = 'PUBLISHED' " +
            "AND a.sticky = true " +
            "AND (a.expireTime IS NULL OR a.expireTime > :now) " +
            "ORDER BY a.publishTime DESC")
    Page<Announcement> findStickyAnnouncements(@Param("now") LocalDateTime now, Pageable pageable);
}
