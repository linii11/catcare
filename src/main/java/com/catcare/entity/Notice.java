package com.catcare.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notice")
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 公告 / 科普 */
    @Column(name = "notice_type", length = 20)
    private String noticeType;

    @Column(name = "pinned")
    private Boolean pinned;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getNoticeType() { return noticeType != null && !noticeType.isEmpty() ? noticeType : "公告"; }
    public void setNoticeType(String noticeType) { this.noticeType = noticeType; }
    public boolean isPinned() { return Boolean.TRUE.equals(pinned); }
    public void setPinned(boolean pinned) { this.pinned = pinned; }
}

