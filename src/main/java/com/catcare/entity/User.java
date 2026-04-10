package com.catcare.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Access(AccessType.FIELD)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 使用 utf8mb4_bin 区分大小写，便于同时存在 admin 与 ADMIN 两个账号 */
    @Column(nullable = false, unique = true, length = 50, columnDefinition = "VARCHAR(50) COLLATE utf8mb4_bin")
    private String username;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 20)
    private String role = "USER";

    @Column(length = 20)
    private String phone;

    @Column(length = 80)
    private String email;

    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /** null 表示默认允许（兼容旧数据） */
    @Column(name = "feed_enabled")
    private Boolean feedEnabled;

    @Column(name = "adoption_enabled")
    private Boolean adoptionEnabled;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void setFeedEnabled(Boolean feedEnabled) {
        this.feedEnabled = feedEnabled;
    }

    public void setAdoptionEnabled(Boolean adoptionEnabled) {
        this.adoptionEnabled = adoptionEnabled;
    }

    /** 数据库原始值，管理端列表/编辑用（null 表示未单独限制，默认允许） */
    public Boolean getFeedEnabledRaw() {
        return feedEnabled;
    }

    public Boolean getAdoptionEnabledRaw() {
        return adoptionEnabled;
    }

    /** 是否允许发帖、评论、点赞（null 视为允许；管理员不受限） */
    public boolean isFeedEnabled() {
        return feedEnabled == null || Boolean.TRUE.equals(feedEnabled);
    }

    /** 是否允许提交领养申请（null 视为允许；管理员不受限） */
    public boolean isAdoptionEnabled() {
        return adoptionEnabled == null || Boolean.TRUE.equals(adoptionEnabled);
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
