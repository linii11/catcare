package com.catcare.repository;

import com.catcare.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findTop5ByOrderByCreatedAtDesc();

    List<Notice> findAllByOrderByCreatedAtDesc();

    /** 置顶但发布时间为空（含历史脏数据）的公告，用于自动取消置顶 */
    List<Notice> findByPinnedIsTrueAndCreatedAtIsNull();
}

